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
a execução completa leva menos de 1 minuto. Para rodar sem pausas (depois de compilar):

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

## Como cada requisito foi resolvido

### Requisitos funcionais

| Item | Como foi resolvido | Cenário |
|---|---|---|
| a | Um único `Elevador`, criado com `ParametrosElevador` (record imutável) lido do `config.csv`. Nasce no estado `Parado`, no andar 0, com a porta aberta. | 01 |
| b | `PainelCabine` com um `Botao` por andar. Vários andares podem ser pedidos; um pedido repetido não entra de novo na fila. | 01 |
| c | Botões de abrir e fechar porta (`AbrirPortaCommand`, `FecharPortaCommand`). Os andares vão de 0 (térreo) a `ultimoAndar`. | 01 |
| d | Estado `Parado`: sem pendências, o elevador fica aguardando no andar. | 01 |
| e | `Parado.aoEntrar()` abre a porta. Com o elevador parado e sem pendências, `FECHAR` é ignorado: a porta nunca fecha parada. | 01 |
| f | Terminada a espera, `Parado` pergunta o destino à estratégia e passa para `Subindo` ou `Descendo`. | 01 |
| g | `Parado.aoSair()` fecha a porta antes de partir. Em movimento, `ABRIR` e `FECHAR` são ignorados. | 01 |
| h | A porta é aberta e fechada pelos próprios estados ao partir e ao chegar (`aoSair()` / `aoEntrar()`), sem ação do usuário. | 01 |
| i | `Painel` (Observer) desenha a caixa do PDF a cada pedido e a cada andar percorrido: fila de requisições em cima, status e andar (progressivo ou regressivo) embaixo. | 01 |
| j | Ao chegar, `Parado.aoEntrar()` abre a porta e tira o andar da fila antes de avisar os observers; o painel mostra `Atual [ n ]`. | 01 |
| k | `BotoeiraPavimento` em cada andar com botões ↑ e ↓ (sem ↓ no térreo e sem ↑ no topo), que geram `ChamadaPavimentoCommand`. | 01 |
| l | `ScanEstrategia`: atende todos os pedidos no sentido atual até o extremo do prédio e só então inverte. É a estratégia padrão do `config.csv`. No cenário, uma chamada no 1 feita durante a subida só é atendida depois de 4, 7 e do extremo 9. | 01 |
| m | `FcfsEstrategia`, `SstfEstrategia` e `ScanEstrategia`. No cenário-base do PDF, a análise de demanda roda as três e mede 16, 10 e 12 pavimentos; o percurso real com SSTF confirma os 10. | 02 |
| n | A estratégia é escolhida por nome no `config.csv` ou trocada durante a execução (`ESTRATEGIA;...` ou `APLICAR_RECOMENDACAO`) por `Elevador.setEstrategia()`, sem alterar a `CentralDeComando`. Vale já na próxima consulta, mesmo em movimento. | 02 |
| o | Quando a estratégia não tem mais destino, o estado volta a `Parado` e o elevador fica no andar onde está. | 01 |
| p | **Requisito novo — análise de demanda:** a central simula FCFS, SSTF e SCAN sobre a fila atual e recomenda o algoritmo que percorre menos pavimentos, **sem mover o elevador real**. Usa **Memento**: o `Elevador` salva seu estado num `Snapshot` opaco, e o `AnalisadorDeDemanda` restaura esse mesmo `Snapshot` num elevador gêmeo para cada estratégia. `APLICAR_RECOMENDACAO` troca para a estratégia recomendada. | 02 |
| Extra | **Emergência de incêndio:** quando a central de incêndio do prédio (equipamento de outro fabricante, com protocolo de registradores) dispara o alarme, o elevador cancela os pedidos, vai ao `andarRetorno` (ou ao `andarAlternativo`, se o retorno estiver afetado), abre a porta e recusa chamadas até o alarme normalizar. Usa **Adapter** (`ModuloIncendioAdapter` traduz os registradores para `SensorDeEmergencia`) e o estado `EmEmergencia`. A análise de demanda fica indisponível durante a emergência. | 03 |

### Requisitos não funcionais

| Requisito | Como foi atendido |
|---|---|
| Mínimo de 5 padrões | 6 padrões: State, Strategy, Observer, Command, Memento e Adapter (tabela acima e diagrama). |
| SOLID | **S:** cada classe tem um papel (o `Painel` só desenha, o `ColetorDeMetricas` só conta, o `LeitorCSV` só lê). **O:** uma estratégia nova é uma classe nova registrada em `Estrategias`, sem mexer no `Elevador`. **L:** qualquer `ElevadorState` ou `EstrategiaEscalonamento` substitui outro. **I:** interfaces pequenas (`Comando`, `ElevadorObserver`, `SensorDeEmergencia`). **D:** o `Elevador` depende de interfaces, não de classes concretas. |
| Encapsulamento | Atributos privados. Os métodos que alteram o elevador (mover, abrir porta, atender andar) são package-private: só os estados, no mesmo pacote, podem chamá-los. O `Snapshot` é opaco. Listas saem como cópias imutáveis (`List.copyOf`). |
| Exceções | Todas filhas de `ElevadorException` (não verificadas). O domínio lança; o `Simulador` mostra a mensagem com `✗` e continua (cenário 04). Erros no `config.csv` ou nos cenários interrompem o programa logo no início, indicando o arquivo e a linha. |
| Reuso | `ColetorDeMetricas` serve ao cenário e à análise de demanda; `EmMovimento` é a base de `Subindo` e `Descendo`; um só `Botao` para todos os botões; um só `LeitorCSV` para configuração e cenários. |
| Baixo acoplamento | Os estados não conhecem a estratégia (perguntam ao `Elevador`); o `Elevador` não conhece os registradores do fabricante (Adapter); o `Simulador` só aperta botões (Command). |
| Sem `System.out` nos métodos | Só o `Main` usa `System.out`, para criar o `Console`. Todas as outras classes escrevem no `Console` recebido no construtor. |
| Cenário fácil de entender | Quatro partes curtas: os requisitos parecidos são cumpridos numa mesma viagem do elevador, com título, comentários no CSV e pausa de 1 s por andar. |

### Requisitos de execução

| Requisito | Como foi atendido |
|---|---|
| E1 — dados por CSV | `config.csv` define o prédio e a estratégia inicial; `cenarios/*.csv` definem as ações. Separador `;`, linhas vazias e com `#` são ignoradas. |
| E2 — fácil de rodar | Só precisa de JDK 17+: sem bibliotecas externas, sem Maven/Gradle. `run.bat` (Windows) e `run.sh` (Linux/macOS) compilam e executam. |
| E3 — cenário organizado | `cenarios/01` a `04`, executados em ordem: (01) uma viagem com SCAN para os itens a a l e o; (02) cenário-base do PDF com os algoritmos, a análise de demanda e a troca em execução (m, n, p); (03) emergência; (04) exceções. |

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
