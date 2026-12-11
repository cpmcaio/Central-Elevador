# Central de Comando de Elevador

| | |
|---|---|
| **Instituição** | IFPB — Campus João Pessoa |
| **Curso** | Sistemas para Internet |
| **Disciplina** | Padrões de Projeto de Software |
| **Período** | 5º |
| **Professor** | Alex Sandro da Cunha Rêgo |
| **Equipe 4** | Caio, Luís Eduardo e Igor |

Simulação em Java de uma central que controla um único elevador: painel da cabine, botoeiras dos pavimentos,
algoritmos de escalonamento trocáveis em execução, painel de status, análise de demanda e integração com a
central de incêndio. Os dados da simulação vêm de arquivos CSV.

> Todas as classes do diagrama estão implementadas. Os cenários de `cenarios/` demonstram cada requisito
> e os documentos de `docs/padroes/` explicam cada padrão.

## Como executar

Requer **JDK 17 ou mais recente** no `PATH` (`javac -version` deve funcionar). Não usa bibliotecas externas
nem Maven/Gradle.

**Windows:** dê dois cliques em `run.bat` ou rode no terminal (no PowerShell, use `.\run.bat`):

```
run.bat
```

**Linux / macOS / Git Bash:**

```
./run.sh
```

**Manualmente** (na pasta do projeto):

```
javac -encoding UTF-8 -d bin -sourcepath src src/app/Main.java
java -Dstdout.encoding=UTF-8 -cp bin app.Main
```

No terminal do Windows, rode `chcp 65001` antes para os acentos aparecerem corretamente (o `run.bat` já faz isso).

O programa lê `config.csv` e todos os arquivos de `cenarios/` em ordem alfabética.

A simulação pausa 1 segundo a cada andar percorrido e entre as partes, para dar tempo de acompanhar o painel;
a execução completa leva cerca de 2 minutos e meio. Para rodar sem pausas (depois de compilar):

```
java -Dpausa=0 -Dstdout.encoding=UTF-8 -cp bin app.Main
```

## Configuração e cenários

`config.csv` (`chave;valor`):

| Chave | Valor | Significado |
|---|---|---|
| `ultimoAndar` | 9 | andares de 0 (térreo) a 9 |
| `passosPortaAberta` | 1 | passos parado de porta aberta antes de partir |
| `andarRetorno` | 0 | destino em emergência |
| `andarAlternativo` | 1 | destino em emergência se o retorno estiver afetado |
| `estrategia` | SCAN | algoritmo inicial: FCFS, SSTF ou SCAN |

Cada arquivo de `cenarios/` demonstra um grupo de requisitos (`acao;arg1;arg2`, linhas com `#` são comentários):

`TITULO;texto` · `NOVO_ELEVADOR` · `CABINE;andar` · `PAVIMENTO;andar;SUBIR|DESCER` · `ABRIR` · `FECHAR` ·
`PASSOS;n` · `ATE_PARAR` · `ESTRATEGIA;FCFS|SSTF|SCAN` · `ANALISAR` · `APLICAR_RECOMENDACAO` ·
`ALARME;andar|andar` · `NORMALIZAR` · `METRICAS`

## Padrões de projeto

| Padrão | Onde | Requisitos | Documento |
|---|---|---|---|
| State | `Elevador` + `ElevadorState` e estados | d, e, f, g, h, o | [state.md](docs/padroes/state.md) |
| Observer | `Elevador` → `Painel`, `ColetorDeMetricas` | i, j | [observer.md](docs/padroes/observer.md) |
| Command | `Botao` → `Comando` → `CentralDeComando` | b, c, k | [command.md](docs/padroes/command.md) |
| Strategy | `Elevador` + `EstrategiaEscalonamento` (FCFS, SSTF, SCAN) | l, m, n | [strategy.md](docs/padroes/strategy.md) |
| Memento | `Elevador.Snapshot` + `AnalisadorDeDemanda` | p | [memento.md](docs/padroes/memento.md) |
| Adapter | `SensorDeEmergencia` ← `ModuloIncendioAdapter` → `ModuloIncendioFabricanteX` | requisito extra | [adapter.md](docs/padroes/adapter.md) |

## Documentação

- Diagrama de classes: [docs/diagrama-de-classes.puml](docs/diagrama-de-classes.puml)
  ([SVG](docs/diagrama-de-classes.svg), [PNG](docs/diagrama-de-classes.png))

## Estrutura

```
src/
├── app/                     Main, Simulador
├── infra/csv/               LeitorCSV, ConversorDeLinha, Configuracao, AcaoCenario, TipoAcao
├── domain/
│   ├── elevador/            Elevador (+ Snapshot), ElevadorState e estados, enums e records
│   ├── comando/             Command: Botao, painéis, comandos, CentralDeComando
│   ├── escalonamento/       Strategy: FCFS, SSTF, SCAN
│   ├── observer/            ElevadorObserver, ColetorDeMetricas
│   ├── analise/             Memento: AnalisadorDeDemanda, ResultadoAnalise
│   ├── emergencia/          Adapter: SensorDeEmergencia, ModuloIncendioAdapter
│   └── excecao/             ElevadorException e filhas
├── externo/fabricantex/     ModuloIncendioFabricanteX (equipamento de terceiros simulado)
└── ui/console/              Console, Painel
```
