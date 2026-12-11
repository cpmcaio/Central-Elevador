# State

> Responsável: Luís

## Problema (itens d, e, f, g, h, o)

O comportamento do elevador depende de **em que situação ele está**:

- parado, ele fica de porta aberta, espera e parte quando há pendências (itens d, e, o);
- em movimento, a porta fica fechada, ele anda um andar por passo e só para quando chega ao destino (itens f, g, h);
- em emergência, ele ignora as chamadas e vai ao andar seguro (requisito extra).

Sem o padrão, o `Elevador` teria um campo `status` e, em cada método (`passo`, `abrirPorta`, `fecharPorta`,
`registrarRequisicao`), um `if/else` ou `switch` sobre esse status. Cada estado novo mexeria em todos eles.

O State resolve isto: o objeto muda de comportamento quando o estado interno muda, e cada estado fica numa classe.

## Papéis (Refactoring Guru)

| Papel | Classe | O que faz |
|---|---|---|
| Context | `Elevador` | Guarda o estado atual (`estado`) e delega a ele `passo()`, `abrirPorta()`, `fecharPorta()` |
| State | `ElevadorState` (abstrata) | Guarda `#elevador` e define `passo()`, `abrirPorta()`, `fecharPorta()`, `aceitarRequisicao()`, `aoEntrar()`, `aoSair()` e `obterStatus()` |
| ConcreteState | `Parado`, `Subindo`, `Descendo`, `EmEmergencia` | Cada um com o comportamento de uma situação |
| (base intermediária) | `EmMovimento` | Código comum de `Subindo` e `Descendo`; cada um só diz sua `direcao()` |

## Fluxo

```
Simulador (PASSOS;n / ATE_PARAR) → CentralDeComando.passo() → Elevador.passo()
  → se o sensor está em alarme e o status não é EMERGENCIA: mudarEstado(new EmEmergencia(this))
  → estado.passo()

Parado.passo():
  sem pendências → não faz nada (item o: fica parado onde está)
  passosRestantes > 0 → decrementa e espera (porta aberta, item e)
  destino = elevador.proximoDestino()          // pergunta à Strategy
  destino acima → mudarEstado(new Subindo)     destino abaixo → mudarEstado(new Descendo)
  destino == andar atual → atende o andar e recomeça a espera

EmMovimento.passo():                           // Subindo e Descendo
  destino = elevador.proximoDestino()
  sem destino → mudarEstado(new Parado)
  destino == andar E há requisição aqui → mudarEstado(new Parado)        // h: chegou
  sentido = rumo ao destino (se já está nele, inverte: extremo do SCAN sem requisição)
  se o sentido mudou → mudarEstado(Subindo ou Descendo)
  elevador.moverUmAndar(sentido)               // notifica DESLOCAMENTO
  chegou ao destino com requisição → mudarEstado(new Parado)

Elevador.mudarEstado(novo):
  estado.aoSair() → estado = novo → novo.aoEntrar() → notifica PARTIDA ou CHEGADA
  Parado.aoEntrar(): abre a porta e atende o andar (remove as requisições dele)
  Parado.aoSair():   fecha a porta
```

Por isso a porta abre sozinha ao chegar (item h) e fecha sozinha ao partir (item f): ela segue a entrada e a
saída do `Parado`.

## Decisões

- **A porta não é um State.** É um `StatusPorta` dentro do `Elevador`, alterado só pelos estados em `aoEntrar()`
  e `aoSair()`. Com duas máquinas de estado (movimento e porta), seria possível mover com a porta aberta.
  Aqui a regra "parado ⇒ porta aberta; em movimento ⇒ porta fechada" é garantida pela própria estrutura.
  Para nenhum observador ver o status antigo com a porta já alterada, `mudarEstado()` troca o estado
  **antes** de chamar `aoSair()` do anterior e `aoEntrar()` do novo; ao fechar a porta na partida, o evento
  já sai como `SUBINDO` ou `DESCENDO`, nunca como `PARADO` com a porta fechada.
- **Cada estado informa o evento da própria entrada** (`eventoDeEntrada()`: `CHEGADA`, `PARTIDA` ou
  `EMERGENCIA`), então o `Elevador` não precisa de `switch` sobre o status para notificar.
- **Os estados disparam as próprias transições** (`elevador.mudarEstado(...)`). A central não orquestra nada.
- **O estado nunca conhece a estratégia.** `EmMovimento` chama `elevador.proximoDestino()` e o `Elevador`
  repassa à `EstrategiaEscalonamento`. State decide *o que fazer agora*; Strategy decide *para onde ir*.
- **Consulta a cada andar.** Como o estado pergunta o destino a cada passo, uma chamada que chega no meio do
  percurso é considerada na hora (cenário 03: o pedido 9, feito em movimento).
- **Parado com porta aberta por `passosPortaAberta` passos.** `ABRIR` reinicia a espera; `FECHAR` a encerra
  (antecipa a partida). Sem pendências, `FECHAR` é ignorado, então a porta nunca fecha parada (item e).
- **O painel não desenha a porta.** O `Painel` ignora o evento `PORTA`; a porta é demonstrada pelo comportamento
  (cenário 02).
- **`EmEmergencia`** (Igor) usa o mesmo mecanismo: cancela as requisições, recusa novas (`aceitarRequisicao`
  devolve `false`) e volta a `Parado` quando o alarme normaliza. Ver `adapter.md`.

## Exceções

- **Ações ignoradas não são erro.** Em movimento, `abrirPorta()` e `fecharPorta()` devolvem `false`; parado sem
  pendências, `fecharPorta()` devolve `false`. A central apenas recebe o `false`.
- `Elevador.registrarRequisicao()` lança `AndarInvalidoException` se o andar é negativo ou passa de
  `ultimoAndar`, `RequisicaoInvalidaException` se a origem não combina com a direção (cabine sem sentido;
  pavimento sem ↑ nem ↓) e `BotaoInexistenteException` para ↑ no último andar e ↓ no térreo.
- `Elevador.moverUmAndar()` lança `IllegalArgumentException` com `NENHUMA` e `IllegalStateException` se o
  movimento saísse do prédio. São erros de programação, que não devem ocorrer.
- `Elevador.restaurar()` lança `AnaliseIndisponivelException` para um Snapshot em emergência.

## Perguntas prováveis

**"Por que não um `switch` sobre o status?"**
Porque cada método do `Elevador` teria o mesmo `switch`, e um estado novo (como `EmEmergencia`, que veio
depois) obrigaria a mexer em todos. Com o State, `EmEmergencia` foi uma classe nova e o `Elevador` só ganhou
uma linha em `passo()`. O único outro ponto que lista os estados é o `switch` de `restaurar()`, que recria o
estado a partir do status guardado no Snapshot (Memento).

**"Qual a diferença entre State e Strategy aqui?"**
No State, o próprio objeto troca de estado conforme o que acontece (parou, partiu, alarme). Na Strategy, quem
está de fora escolhe o algoritmo (`ESTRATEGIA;SSTF`). O estado muda sozinho; a estratégia é trocada por comando.

**"Por que a porta não tem State próprio?"**
Duas máquinas de estado poderiam se contradizer (porta aberta com elevador subindo). Com a porta como atributo
alterado só pelos estados, essa combinação é impossível.

**"Para que serve `EmMovimento`?"**
`Subindo` e `Descendo` só diferem no sentido. Todo o `passo()` está em `EmMovimento`, e cada filho informa a
`direcao()`. É só reaproveitamento de código por herança (tem forma de Template Method, mas não declaramos
como padrão).
