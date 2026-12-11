# Strategy

> Responsável: Caio

## Problema (itens l, m, n)

Dada a lista de pedidos, o elevador precisa decidir **para onde ir primeiro**, e há mais de uma resposta
razoável: seguir a ordem de chegada, ir ao mais próximo ou varrer o prédio num sentido (SCAN, o protocolo
principal). O PDF diz que o algoritmo deve poder ser trocado, até em tempo de execução, sem alterar o código
da central (item n).

Com o algoritmo dentro do `Elevador`, cada protocolo novo exigiria mexer nele, e a troca em execução seria um
`if` espalhado.

O Strategy resolve isto: cada algoritmo é uma classe com a mesma interface, e o `Elevador` usa a atual.

## Papéis (Refactoring Guru)

| Papel | Classe | O que faz |
|---|---|---|
| Context | `Elevador` | Guarda a `estrategia` e a consulta em `proximoDestino()`; `setEstrategia()` troca |
| Strategy | `EstrategiaEscalonamento` | `nome()` e `proximoDestino(andarAtual, sentido, ultimoAndar, pendentes)` |
| ConcreteStrategy | `FcfsEstrategia`, `SstfEstrategia`, `ScanEstrategia` | Um algoritmo cada |

`Estrategias` (`porNome()` e `todas()`) é só uma fábrica, e não conta como padrão. Uma estratégia nova só
precisa entrar no bloco `static` dela.

## Fluxo

```
EmMovimento.passo() / Parado.passo()
  → Elevador.proximoDestino()
      → estrategia.proximoDestino(andarAtual, ultimoSentido, ultimoAndar, List.copyOf(pendentes))
          devolve Optional<Integer>: o andar de destino, ou vazio se não há pendências

Simulador (ESTRATEGIA;SSTF)
  → Estrategias.porNome("SSTF")        // lança ConfiguracaoInvalidaException se o nome não existe
  → CentralDeComando.trocarEstrategia(e) → Elevador.setEstrategia(e) → notifica ESTRATEGIA
```

Os três algoritmos, com as pendências na ordem de chegada:

| Estratégia | Regra |
|---|---|
| FCFS | O andar da primeira requisição da lista |
| SSTF | O andar mais próximo; empate: o do sentido atual (parado conta como subir) |
| SCAN | Vai no sentido atual até o **extremo** antes de inverter; atende as paradas do caminho; ignora o sentido ↑/↓ das chamadas |

## Resultado do cenário-base (cenário 02)

Parado no 5, requisições 8, 3↑, 1 e 7↓, nesta ordem. No cenário, os três números aparecem no `ANALISAR`
(a análise de demanda roda as três estratégias num gêmeo); depois o elevador real percorre o caminho do SSTF:

| Estratégia | Percurso | Pavimentos |
|---|---|---|
| FCFS | 5→8→3→1→7 (passa pelo 7 sem parar indo ao 8) | 3+5+2+6 = **16** |
| SSTF | 5→7→8→3→1 | 2+1+5+2 = **10** |
| SCAN | 5→7→8→9, inverte sem abrir a porta, →3→1 | 4 (5→9) + 8 (9→1) = **12** |

## Decisões

- **Estratégias sem estado.** Recebem uma cópia da lista e o sentido por parâmetro, e não guardam nada entre
  chamadas. O sentido de varredura fica em `Elevador.ultimoSentido`, que sobrevive às paradas; é isso que
  permite trocar de estratégia no meio do percurso.
- **Regra de parada.** A estratégia só diz o destino. O elevador para quando `andarAtual == destino` **e** há
  requisição naquele andar. No extremo do SCAN sem requisição, ele inverte sem abrir a porta.
- **SCAN vai ao extremo.** Parar antes (no último pedido) seria LOOK e daria 10, não 12 (cenário 02). No cenário 01, uma chamada no 1 feita
  durante a subida só é atendida depois dos pedidos de cima e do extremo 9 (item l).
- **Troca em execução (item n).** A troca (`ESTRATEGIA;...` ou `APLICAR_RECOMENDACAO`) vale já na próxima
  consulta, mesmo com o elevador em movimento, sem recriar o elevador nem alterar a central. No cenário 02,
  `APLICAR_RECOMENDACAO` troca de SCAN para SSTF e o percurso seguinte já é o do SSTF (10 pavimentos).
- **State × Strategy.** O estado nunca conhece a estratégia: ele chama `elevador.proximoDestino()`.

## Exceções

- `Estrategias.porNome()` lança `ConfiguracaoInvalidaException` para um nome desconhecido, com a lista de
  nomes válidos. O `Main` usa isso para validar o `config.csv` (com o número da linha); o `Simulador`, para
  `ESTRATEGIA;...`, mostra a mensagem com `✗` e continua.
- Sem pendências, as estratégias devolvem `Optional.empty()` (não é erro): o elevador fica parado (item o).

## Perguntas prováveis

**"Por que SCAN e não LOOK?"**
O cenário-base do projeto (parado no 5, pedidos 8, 3↑, 1, 7↓) dá 12 pavimentos para o SCAN. O LOOK pararia no último pedido (8) e daria 10.
O SCAN vai ao extremo (andar 9) antes de inverter.

**"Como a troca em tempo de execução funciona?"**
`Elevador.setEstrategia()` só troca a referência. Como o estado consulta a estratégia a cada andar e as
estratégias não guardam estado, a próxima consulta já usa o novo algoritmo.

**"Onde está o Strategy, se existe `Estrategias.porNome()`?"**
No `Elevador` (Context) e nas três classes que implementam a interface. `Estrategias` só converte um nome
(do CSV) em objeto.
