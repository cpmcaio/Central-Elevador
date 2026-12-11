# Command

> Responsável: Caio

## Problema (itens b, c, k)

O usuário aperta botões: os andares e os botões de abrir e fechar porta dentro da cabine (itens b, c) e os
botões ↑ e ↓ em cada pavimento (item k). Cada botão pede uma ação diferente ao elevador, mas todos têm a
mesma forma: "foi apertado". Sem o padrão, o código que trata o clique precisaria de um `if` por botão e
conheceria o `Elevador`.

Alguns botões **não existem**: não há ↓ no térreo nem ↑ no último andar, e a cabine só tem botões até o último
andar.

O Command resolve isto: cada pedido vira um objeto (`Comando`) que o botão guarda e executa, sem saber o que ele faz.

## Papéis (Refactoring Guru)

| Papel | Classe | O que faz |
|---|---|---|
| Command | `Comando` (interface) | `executar()` |
| ConcreteCommand | `ChamarAndarCabineCommand` | Registra `Requisicao.daCabine(andar)` |
| ConcreteCommand | `ChamadaPavimentoCommand` | Registra `Requisicao.doPavimento(andar, direcao)` |
| ConcreteCommand | `AbrirPortaCommand`, `FecharPortaCommand` | Pedem à central para abrir e fechar a porta |
| Invoker | `Botao` | Guarda o `Comando` e o executa em `pressionar()` |
| Receiver | `CentralDeComando` | Quem sabe fazer o trabalho; repassa ao `Elevador` |
| Client | `ConfiguradorDePaineis` | Cria os comandos, os liga à central e monta os botões |

`PainelCabine` e `BotoeiraPavimento` agrupam os botões de cada lugar e validam se o botão existe.

## Fluxo

```
Simulador (CABINE;3)
  → PainelCabine.pressionarAndar(3)
      andar fora de 0..último → throw BotaoInexistenteException
      → Botao.pressionar()
          → ChamarAndarCabineCommand.executar()
              → CentralDeComando.registrarRequisicao(Requisicao.daCabine(3))
                  → Elevador.registrarRequisicao(r)         // recusa duplicada ou em emergência

Simulador (PAVIMENTO;5;SUBIR)
  → BotoeiraPavimento(5).pressionarSubir()
      botão ausente (null) → throw BotaoInexistenteException
      → Botao.pressionar() → ChamadaPavimentoCommand.executar() → central.registrarRequisicao(...)
```

`ConfiguradorDePaineis.criarBotoeiras()` deixa `null` o ↓ do térreo e o ↑ do último andar. As botoeiras são
guardadas por andar, e o `Simulador` acha a do andar pelo índice.

## Decisões

- **O `Simulador` só aperta botões.** Nunca registra requisição direto na central; assim, o que o usuário
  faz passa pelo mesmo caminho dos botões.
- **A central é o Receiver único.** Os comandos dependem só dela, não do `Elevador`. Ela também serve de ponto
  de entrada para `passo()`, `trocarEstrategia()` e `analisarDemanda()`, que não vêm de botões.
- **Botão inexistente é `null`, e pressioná-lo lança exceção.** A regra do térreo e do topo fica na montagem
  (`ConfiguradorDePaineis`); a botoeira só aplica o `null`.
- **Sem cancelamento.** O PDF pede que cada pavimento acionado não possa ser cancelado: não há botão nem comando
  de cancelar, e apertar um andar de novo não cria pedido repetido (cenário 04).
- **Retorno `boolean` da central.** `registrarRequisicao`, `abrirPorta` e `fecharPorta` informam se a ação valeu,
  mas os comandos descartam o resultado: um botão ignorado (ex.: `ABRIR` em movimento) não é erro.

## Exceções

- `BotaoInexistenteException` (filha de `ElevadorException`): cabine com andar fora do prédio, ↓ no térreo,
  ↑ no último andar, ou botoeira de um andar que não existe. O `Simulador` mostra a mensagem com `✗` e continua
  (cenários 04 e 09).
- `AndarInvalidoException`: o `Elevador` recusa uma requisição acima do último andar. Pelos botões isso não
  chega a ocorrer, porque o botão nem existe.

## Perguntas prováveis

**"Por que não chamar `elevador.registrarRequisicao(...)` direto no `Simulador`?"**
O botão não saberia o que faz: o `Simulador` teria um `switch` por tipo de botão. Com o Command, o botão só
executa um `Comando`, e um botão novo é uma classe nova mais uma linha no `ConfiguradorDePaineis`.

**"Quem é o Client?"**
O `ConfiguradorDePaineis`: cria os comandos concretos, entrega a central a cada um e os coloca nos botões.

**"Para que serve a `CentralDeComando`, se só repassa ao `Elevador`?"**
Ela isola os comandos do `Elevador` e é a porta de entrada do sistema (a "central de comando" do enunciado).
Os comandos de botão usam só três métodos dela.
