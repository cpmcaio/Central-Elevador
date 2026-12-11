# Memento

> Responsável: Igor

## Problema (item p)

O item n pede que o elevador possa ser configurado "para otimizar o tempo de espera ou o consumo de energia,
dependendo da demanda do edifício". Para escolher o algoritmo com base na demanda **atual**, a central precisa
experimentar FCFS, SSTF e SCAN sobre a mesma lista de requisições e comparar o percurso de cada um.

O elevador real não pode se mover durante esse teste. A simulação precisa partir exatamente do estado atual
(andar, status, porta, sentido e pendências), e isso precisa acontecer três vezes a partir do **mesmo ponto**.
Esse estado é interno ao `Elevador` e, sem o Memento, só sairia de lá por getters e setters que qualquer
classe poderia usar para teletransportar o elevador.

O Memento resolve isto: guardar e devolver o estado interno de um objeto **sem expor esse estado**.

## Papéis (Refactoring Guru)

| Papel | Classe | O que faz |
|---|---|---|
| Originator | `Elevador` | `salvar()` cria o Snapshot; `restaurar(s)` volta a ele |
| Memento | `Elevador.Snapshot` | Classe aninhada, imutável, com campos e construtor privados |
| Caretaker | `AnalisadorDeDemanda` | Guarda o Snapshot e o devolve ao gêmeo, sem ler o conteúdo |

## Fluxo

```
Simulador (ANALISAR)
  → CentralDeComando.analisarDemanda()
    → AnalisadorDeDemanda.analisar(real)
        se real em EMERGENCIA ou sem estratégias: throw AnaliseIndisponivelException
        s     = real.salvar()
        gemeo = new Elevador(real.getParametros(), estrategias[0], SensorDeEmergencia.inativo())
        gemeo.assinar(coletor)                       // só o ColetorDeMetricas, nunca o Painel
        for (cada estratégia e):
          resultados.add(simular(gemeo, s, e)):
            gemeo.restaurar(s)                       // volta ao mesmo ponto de partida
            gemeo.setEstrategia(e)
            coletor.zerar()
            gemeo.passo() até não haver pendências e o status ser PARADO
            (se chegar a 1000 passos: throw AnaliseIndisponivelException)
            → ResultadoAnalise(e.nome(), pavimentos, paradas)
  → AnalisadorDeDemanda.recomendar(resultados)       // menos pavimentos; empate: menos paradas
```

As estratégias comparadas vêm da chave `estrategiasAnalise` do `config.csv` (se ausente, todas as registradas).
No cenário base do PDF, o resultado é FCFS 16, SSTF 10 e SCAN 12; a recomendação é SSTF. O `METRICAS` logo
depois do `ANALISAR` mostra 0, o que prova que o elevador real não se moveu.

## Decisões

**O que o Snapshot não guarda, e por quê.**
- **A estratégia:** é justamente o que a análise troca. O Snapshot descreve onde o elevador está, não como
  ele decide.
- **Os observers:** o gêmeo não pode desenhar no `Painel` nem contar no coletor do cenário. Se os observers
  viessem junto, a análise apareceria na tela como se o elevador real andasse.
- **A contagem de porta do `Parado`:** o estado é recriado do zero (`new Parado(this)`). Na análise, a diferença
  é no máximo um tique de espera, igual para as três estratégias, então a comparação não muda.

**Por que o estado é recriado no `restaurar()`.** Cada objeto de estado guarda uma referência ao seu
`Elevador`. Reaproveitar o estado do elevador real faria o gêmeo mover o elevador real. Por isso, `restaurar()`
cria o estado a partir do `StatusElevador`, sempre com `new ...(this)`.

**Por que não `clone()`.** Um clone copiaria a lista de observers (o gêmeo desenharia no painel real) e o
objeto de estado, que aponta para o elevador original. Seria uma cópia rasa, que exige cuidado em cada campo
novo e quebra o encapsulamento do mesmo jeito.

**Um gêmeo só.** O mesmo gêmeo é restaurado três vezes. Isso também mostra o ponto do padrão: o mesmo
Memento pode ser aplicado várias vezes.

## Exceções

Cada erro é testado com um `if` no início do método e disparado com `throw`, sem esconder a verificação em
métodos utilitários:

| Situação | Onde | Exceção |
|---|---|---|
| Lista de estratégias nula | construtor | `IllegalArgumentException` |
| Elevador nulo | `analisar()` | `IllegalArgumentException` |
| Elevador em emergência | `analisar()` | `AnaliseIndisponivelException` |
| Nenhuma estratégia na lista | `analisar()` | `AnaliseIndisponivelException` |
| Estratégia não termina em 1000 passos | `simular()` | `AnaliseIndisponivelException` |
| Nenhum resultado para recomendar | `recomendar()` | `AnaliseIndisponivelException` |

- `IllegalArgumentException` indica erro de programação (alguém passou `null`).
- `AnaliseIndisponivelException` é uma situação do sistema que o `Simulador` mostra na tela com `✗`.
- O `Elevador.salvar()` também recusa a emergência. O `analisar()` testa antes para que a regra fique visível
  no próprio Caretaker.
- O limite de 1000 passos impede que uma estratégia com defeito trave o programa num laço infinito.

## Perguntas prováveis

**"Por que não getters e setters?"**
Getters e setters públicos para andar, porta e status deixariam qualquer classe colocar o elevador no
andar 7 de porta aberta em movimento, e isso não é o objetivo. O Snapshot é opaco: só o `Elevador` consegue
ler o que está dentro, e o `AnalisadorDeDemanda` apenas o guarda e o devolve.

**"Por que não `clone()`?"**
O clone copiaria os observers e os objetos de estado, que apontam para o elevador original. O gêmeo moveria o
elevador real ou desenharia no painel. O Snapshot copia só os dados necessários, e o `Elevador` decide como
reconstruir o resto.

**"Isso é ferramenta de teste?"**
Não. É uma funcionalidade do sistema, pedida no item n: escolher o algoritmo conforme a demanda do edifício.
A central consulta a análise em tempo de execução, com a fila real, e pode aplicar a recomendação na hora
(`APLICAR_RECOMENDACAO`). Também não é desfazer (undo): o elevador real nunca volta no tempo.
