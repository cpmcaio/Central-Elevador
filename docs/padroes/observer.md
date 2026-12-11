# Observer

> Responsável: Luís

## Problema (itens i, j)

O painel precisa mostrar, a cada mudança, o status (subindo, descendo, parado), o andar parcial e a fila de
requisições, no formato de caixa do PDF:

```
+------------------+
| 8  3  1  7       |     fila de requisições
+------------------+
| Subindo    [ 6 ] |     status e andar parcial
+------------------+
```

Há também as métricas de pavimentos e paradas (usadas no cenário e na análise de demanda). Se o `Elevador`
chamasse o `Painel` e o `ColetorDeMetricas` diretamente, ficaria acoplado a eles, e outro interessado (um log,
um painel gráfico) obrigaria a alterar o `Elevador`.

O Observer resolve isto: o `Elevador` avisa quem estiver inscrito, sem conhecer quem são.

## Papéis (Refactoring Guru)

| Papel | Classe | O que faz |
|---|---|---|
| Publisher | `Elevador` | Mantém `List<ElevadorObserver>`, com `assinar()`, `cancelar()` e `notificar(TipoEvento)` privado |
| Subscriber | `ElevadorObserver` (interface) | `atualizar(SituacaoElevador)` |
| ConcreteSubscriber | `Painel` | Desenha a caixa no `Console` |
| ConcreteSubscriber | `ColetorDeMetricas` | Conta pavimentos (`DESLOCAMENTO`) e paradas (`CHEGADA`) |
| (evento) | `SituacaoElevador` (record) | `tipo`, `status`, `andarAtual`, `porta`, `requisicoes` |

## Fluxo

```
Elevador.moverUmAndar(d)
  → andarAtual muda
  → notificar(TipoEvento.DESLOCAMENTO)
      s = new SituacaoElevador(tipo, status, andarAtual, porta, pendentes)   // cópia imutável
      for (cada observer de List.copyOf(observers)): o.atualizar(s)
          Painel.atualizar(s)             → desenha a caixa com a fila e "Subindo [ n ]"
          ColetorDeMetricas.atualizar(s)  → pavimentos++
```

O `Elevador` notifica em: requisição registrada (`REQUISICAO`), partida e chegada ao mudar de estado
(`PARTIDA`, `CHEGADA`, `EMERGENCIA`), cada andar percorrido (`DESLOCAMENTO`), porta aberta ou fechada (`PORTA`) e
troca de estratégia (`ESTRATEGIA`).

O `Simulador` inscreve os dois observers a cada `NOVO_ELEVADOR`:
`elevador.assinar(new Painel(console))` e `elevador.assinar(metricas)`.

## Decisões

- **O evento é um record imutável.** `SituacaoElevador` copia a lista (`List.copyOf`), então um observer não
  consegue alterar a fila do elevador.
- **Um tipo de evento por motivo.** Cada subscriber filtra o que quer: o `Painel` desenha a caixa só em
  `REQUISICAO`, `DESLOCAMENTO`, `CHEGADA` e `EMERGENCIA`; em `PORTA` escreve uma linha própria
  (`Porta: Aberta` / `Porta: Fechada`), porque a caixa do PDF não tem a porta; ignora `PARTIDA` e `ESTRATEGIA`
  (repetiriam a mesma fila no mesmo andar). O `ColetorDeMetricas` só usa `DESLOCAMENTO` e `CHEGADA`.
- **Cópia da lista de observers ao notificar.** Um observer pode se cancelar durante o aviso sem quebrar o laço.
- **O `Painel` não usa `System.out`.** Escreve no `Console`, que recebe o `PrintStream` do `Main`.
- **O gêmeo da análise não tem `Painel`.** O `AnalisadorDeDemanda` assina só um `ColetorDeMetricas` próprio no
  gêmeo; senão a simulação apareceria na tela como se o elevador real andasse (ver `memento.md`).
- **`PainelCabine` (botões) não é Observer.** É o conjunto de botões do Command, não a tela de status.

## Exceções

- `Elevador.assinar(null)` lança `NullPointerException` (`Objects.requireNonNull`): erro de programação.
- `SituacaoElevador` também recusa `tipo`, `status` ou `porta` nulos no construtor compacto.
- `Elevador.cancelar()` de um observer que não está inscrito não faz nada.

## Perguntas prováveis

**"Por que Observer e não o `Elevador` chamar o `Painel`?"**
Porque o `Elevador` ficaria dependente da interface de saída. Hoje há dois assinantes (`Painel` e métricas) e
o gêmeo da análise de demanda usa só as métricas. Isso funciona porque o `Elevador` conhece apenas a interface
`ElevadorObserver`.

**"O modelo é push ou pull?"**
Push: o `Elevador` envia o `SituacaoElevador` pronto. O subscriber não consulta o `Elevador`, então não precisa
de getters de estado interno e não vê a lista real de pendências.

**"A fila do painel mostra requisições duplicadas?"**
Não. O `Elevador` não registra a mesma `Requisicao` duas vezes, e o `Painel` mostra cada andar uma só vez.
