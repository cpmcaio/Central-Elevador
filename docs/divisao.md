# Divisão de arquivos

Cada arquivo tem **um único dono**. Os arquivos **base** já estão completos e não devem ser editados
nas branches individuais; se algo precisar mudar neles, combine com a equipe e faça numa branch própria.
Os esqueletos começam com `// RESPONSÁVEL: <nome> — <padrão>` e têm `TODO` nos métodos.

| Arquivo | Dono |
|---|---|
| `src/app/Main.java` | base |
| `src/app/Simulador.java` | base |
| `src/infra/csv/LeitorCSV.java`, `ConversorDeLinha.java`, `Configuracao.java`, `AcaoCenario.java`, `TipoAcao.java` | base |
| `src/domain/elevador/Elevador.java` (com `Snapshot`) | base |
| `src/domain/elevador/ElevadorState.java` | base |
| `src/domain/elevador/StatusElevador.java`, `StatusPorta.java`, `Direcao.java`, `Origem.java`, `TipoEvento.java` | base |
| `src/domain/elevador/ParametrosElevador.java`, `Requisicao.java`, `SituacaoElevador.java` | base |
| `src/domain/elevador/Parado.java`, `EmMovimento.java`, `Subindo.java`, `Descendo.java` | Luís — State |
| `src/domain/elevador/EmEmergencia.java` | Igor — State + Adapter |
| `src/domain/comando/Comando.java`, `CentralDeComando.java` | base |
| `src/domain/comando/Botao.java`, `PainelCabine.java`, `BotoeiraPavimento.java`, `ConfiguradorDePaineis.java` | Caio — Command |
| `src/domain/comando/ChamarAndarCabineCommand.java`, `ChamadaPavimentoCommand.java`, `AbrirPortaCommand.java`, `FecharPortaCommand.java` | Caio — Command |
| `src/domain/escalonamento/EstrategiaEscalonamento.java` | base |
| `src/domain/escalonamento/FcfsEstrategia.java`, `SstfEstrategia.java`, `ScanEstrategia.java`, `Estrategias.java` | Caio — Strategy |
| `src/domain/observer/ElevadorObserver.java` | base |
| `src/domain/observer/ColetorDeMetricas.java` | Luís — Observer |
| `src/ui/console/Console.java` | base |
| `src/ui/console/Painel.java` | Luís — Observer |
| `src/domain/analise/ResultadoAnalise.java` | base |
| `src/domain/analise/AnalisadorDeDemanda.java` | Igor — Memento |
| `src/domain/emergencia/SensorDeEmergencia.java` | base |
| `src/domain/emergencia/ModuloIncendioAdapter.java` | Igor — Adapter |
| `src/externo/fabricantex/ModuloIncendioFabricanteX.java` | Igor — Adapter |
| `src/domain/excecao/*.java` (6 exceções) | base |
| `config.csv`, `run.sh`, `run.bat`, `.gitattributes` | base |
| `cenarios/01-inicializacao.csv`, `cenarios/09-excecoes.csv` | base |
| `cenarios/02-portas-e-estados.csv`, `cenarios/03-painel.csv` | Luís |
| `cenarios/04-botoes.csv`, `cenarios/05-algoritmos.csv`, `cenarios/06-troca-em-execucao.csv` | Caio |
| `cenarios/07-analise-de-demanda.csv`, `cenarios/08-emergencia.csv` | Igor |
| `docs/padroes/state.md`, `docs/padroes/observer.md` | Luís |
| `docs/padroes/command.md`, `docs/padroes/strategy.md` | Caio |
| `docs/padroes/memento.md`, `docs/padroes/adapter.md` | Igor |
| `docs/diagrama-de-classes.puml`, `README.md`, `docs/divisao.md` | base |

## Dependências entre donos

- `Elevador.passo()` consulta o sensor antes de delegar ao estado. Enquanto o `ModuloIncendioAdapter` (Igor)
  for esqueleto, `PASSOS` e `ATE_PARAR` mostram "não implementado". Para testar estados e estratégias antes
  disso, crie o elevador com `SensorDeEmergencia.inativo()`.
- O `Simulador` localiza a botoeira pelo índice da lista: `criarBotoeiras` deve devolver a botoeira do andar `i`
  na posição `i`.
- O `Simulador` aperta botões; ele só chama a `CentralDeComando` direto para `passo`, troca de estratégia e análise.
