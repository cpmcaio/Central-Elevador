# Central de Comando de Elevador

| | |
|---|---|
| **Instituição** | IFPB — Campus João Pessoa |
| **Curso** | Sistemas para Internet |
| **Disciplina** | Padrões de Projeto de Software |
| **Período** | 5º |
| **Professor** | Alex Sandro da Cunha Rêgo |
| **Equipe 6** | Caio, Luís Eduardo e Igor |
| **Repositório** | https://github.com/cpmcaio/Central-Elevador |

Simulação em Java de uma central que controla um único elevador: painel da cabine, botoeiras dos pavimentos,
algoritmos de escalonamento trocáveis em execução, painel de status, análise de demanda e integração com a
central de incêndio. Os dados da simulação vêm de arquivos CSV.

> Todas as classes do diagrama estão implementadas. Os cenários de `cenarios/` demonstram cada requisito
> e os documentos de `docs/padroes/` explicam cada padrão.

## Como executar

Requer **JDK 17 ou mais recente** no `PATH` (`javac -version` deve funcionar). Não usa bibliotecas externas
nem Maven/Gradle.

**Windows:** dê dois cliques em `run.bat` ou rode no terminal:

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

O programa lê `config.csv` e todos os arquivos de `cenarios/` em ordem alfabética, na pasta atual ou na
pasta passada como argumento (`java -cp bin app.Main /caminho/do/projeto`).

## Configuração e cenários

`config.csv` (`chave;valor`):

| Chave | Valor | Significado |
|---|---|---|
| `ultimoAndar` | 9 | andares de 0 (térreo) a 9 |
| `passosPortaAberta` | 1 | passos parado de porta aberta antes de partir |
| `andarRetorno` | 0 | destino em emergência |
| `andarAlternativo` | 1 | destino em emergência se o retorno estiver afetado |
| `estrategia` | SCAN | algoritmo inicial: FCFS, SSTF ou SCAN |
| `estrategiasAnalise` | FCFS,SSTF,SCAN | (opcional) estratégias que o `ANALISAR` compara, separadas por vírgula; ausente = todas |

Cada arquivo de `cenarios/` demonstra um grupo de requisitos (`acao;arg1;arg2`, linhas com `#` são comentários):

Argumentos mal formados (número, direção, nome de estratégia) interrompem o programa na leitura, com arquivo e linha.

`TITULO;texto` · `NOVO_ELEVADOR` · `CABINE;andar` · `PAVIMENTO;andar;SUBIR|DESCER` · `ABRIR` · `FECHAR` ·
`PASSOS;n` · `ATE_PARAR` · `ESTRATEGIA;FCFS|SSTF|SCAN` · `ANALISAR` · `APLICAR_RECOMENDACAO` ·
`ALARME;andar|andar` · `NORMALIZAR` · `METRICAS`

## Requisitos atendidos

| Requisito | Como foi resolvido | Cenário |
|---|---|---|
| a | `Elevador` nasce `Parado`, no térreo, de porta aberta; `ultimoAndar` vem do `config.csv` e `ParametrosElevador` é imutável | 01 |
| b, c | `PainelCabine`: um `Botao` por andar (0 a n) mais abrir e fechar porta | 04 |
| d, e | `Parado` mantém a porta aberta; `FECHAR` sem pendências é ignorado | 02 |
| f, g, h | `Subindo`/`Descendo` (`EmMovimento`); a porta fecha em `Parado.aoSair()` e abre em `Parado.aoEntrar()` | 02 |
| i, j | `Painel` (Observer) mostra a lista de requisições e `Subindo/Descendo/Atual [andar]` | 03 |
| k | `BotoeiraPavimento`: ↑ e ↓ por andar, sem ↓ no térreo e sem ↑ no último andar | 04 |
| l | `ScanEstrategia` sobe atendendo tudo acima antes de descer | 05, 05b |
| m, n | `FcfsEstrategia`, `SstfEstrategia`, `ScanEstrategia`; troca por `config.csv` ou `ESTRATEGIA;...` em execução | 05, 06 |
| o | sem pendências o elevador fica parado onde está | 02 |
| p | `AnalisadorDeDemanda` (Memento) simula as estratégias sem mover o elevador e recomenda a melhor; Adapter para a central de incêndio | 07, 08 |
| SOLID, encapsulamento, reuso | dependências por interface; estados e comandos sem `if` por tipo; coleções devolvidas por cópia | — |
| Exceções | `ElevadorException` e filhas (andar, botão, requisição, configuração, cenário, análise) | 09 |
| Sem `System.out` no domínio | só o `Main` conhece `System.out`; o resto escreve pelo `Console` | — |
| E1, E2, E3 | `config.csv` e `cenarios/*.csv`; `run.sh`/`run.bat`; um cenário por grupo de requisitos | todos |

Decisões em aberto no enunciado:

- **SCAN, não LOOK:** vai até o último andar antes de inverter (12 pavimentos no cenário-base, como no PDF).
- **SSTF:** em empate, prefere o sentido atual (parado conta como subir).
- **Andares:** de `0` a `ultimoAndar`; fora disso, `AndarInvalidoException`.
- **SCAN e chamadas externas:** ignora o sentido ↑/↓ da chamada; para no andar quando passa por ele.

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
