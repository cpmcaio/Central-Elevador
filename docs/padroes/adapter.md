# Adapter

> Responsável: Igor

## Problema (requisito extra: emergência)

Em caso de incêndio, o elevador deve parar de atender chamadas e levar os passageiros a um andar seguro.
Quem detecta o fogo é a central de incêndio do prédio, um equipamento de **outro fabricante**
(`ModuloIncendioFabricanteX`). Ele tem protocolo fixo de registradores, no estilo Modbus:

| Registrador | Significado |
|---|---|
| 40001 (`REG_STATUS`) | 0 = normal, 1 = alarme |
| 40002 (`REG_ZONAS`) | máscara de bits: bit *i* ligado = fogo no andar *i* |

O `Elevador` quer outra coisa: perguntar "há alarme?" e "quais andares estão afetados?". Não podemos alterar
o equipamento, e não queremos que o domínio conheça endereços de registrador nem máscaras de bits.

O Adapter resolve isto: fazer uma classe com interface incompatível funcionar com o cliente sem alterar
nenhum dos dois.

## Papéis (Refactoring Guru)

| Papel | Classe | O que faz |
|---|---|---|
| Client | `Elevador` | Consulta o sensor a cada `passo()` |
| Target | `SensorDeEmergencia` | `emAlarme()` e `andaresAfetados()`, a interface que o domínio entende |
| Adapter | `ModuloIncendioAdapter` | Implementa o Target lendo os registradores do Adaptee |
| Adaptee | `ModuloIncendioFabricanteX` | Equipamento de terceiros: `lerRegistrador()` e `escreverRegistrador()` |

É um **Adapter de objeto**: o adapter recebe o módulo no construtor (composição), em vez de herdar dele.

## Fluxo

```
Simulador (ALARME;6)  → modulo.escreverRegistrador(40002, 1 << 6); escreverRegistrador(40001, 1)

Elevador.passo()
  → sensor.emAlarme()                         // ModuloIncendioAdapter
      → modulo.lerRegistrador(40001) != 0
  → se alarme e status ≠ EMERGENCIA: mudarEstado(new EmEmergencia(this))
      EmEmergencia.aoEntrar(): cancela requisições, escolhe o destino, fecha a porta
                               (ou abre, se já está no destino)
  → estado.passo()
      EmEmergencia.passo():
        elevador.andaresAfetados() → sensor.andaresAfetados()
            → decodifica lerRegistrador(40002): bit i → andar i
        anda 1 andar rumo ao destino; ao chegar, abre a porta
        no destino e com o alarme normalizado → mudarEstado(new Parado(...))
```

O destino é o `andarRetorno` do `config.csv`. Se esse andar estiver entre os afetados, o destino passa a ser o
`andarAlternativo`. Se os dois estiverem afetados, o elevador mantém o alternativo: é o único destino seguro
configurado, e trocar de destino a cada passo faria o elevador oscilar sem nunca abrir a porta. Enquanto o
alarme dura, o destino é reavaliado a cada passo, porque o fogo pode chegar ao andar de retorno. Se o destino
muda, a porta é ajustada como no `aoEntrar()`: fecha para seguir viagem ou abre se o elevador já está no novo
destino (ex.: descia rumo ao 0, está no 1 e o fogo chega ao 0).

Durante a emergência, `aceitarRequisicao()` devolve `false`: botões da cabine e dos pavimentos não registram
nada. A análise de demanda também fica indisponível: o `AnalisadorDeDemanda.analisar()` lança
`AnaliseIndisponivelException`.

## Decisões

- **Premissa:** o `ModuloIncendioFabricanteX` representa um equipamento de terceiros com protocolo fixo. Por
  isso ele fica em outro pacote (`externo.fabricantex`) e não é alterado pelo projeto.
- **Sem estado no adapter:** cada chamada lê o registrador na hora, então o elevador sempre vê o valor atual da
  central de incêndio.
- **`Set` imutável:** quem recebe a lista de andares afetados não consegue alterá-la.
- **`SensorDeEmergencia.inativo()`:** o gêmeo da análise de demanda usa um sensor que nunca dispara. Isso só é
  possível porque o `Elevador` depende da interface (Target), não do equipamento. É o princípio da inversão de
  dependência (o D do SOLID).

## Exceções

- **Construtor do adapter:** `if (modulo == null)` lança `IllegalArgumentException`. Um adapter sem módulo não
  tem o que traduzir, e o erro aparece na montagem, não no meio de um `passo()`.
- **Registrador inexistente:** quem lança `IllegalArgumentException` é o próprio `ModuloIncendioFabricanteX`.
  O adapter só lê os endereços 40001 e 40002, então isso não acontece.
- **`EmEmergencia`:** não lança exceção. Recusar requisições é comportamento normal do estado
  (`aceitarRequisicao()` devolve `false`), não um erro.

## Pergunta provável

**"Por que não escreveram o sensor já com a interface certa?"**
Porque o sensor não é nosso. A premissa do requisito é que a central de incêndio já existe no prédio e vem de
outro fabricante, com protocolo de registradores que não podemos mudar. Se escrevêssemos o `Elevador` direto
contra os registradores, o domínio ficaria preso a esse fabricante: trocar de central obrigaria a mexer no
`Elevador`. Com o Adapter, trocar de fabricante é só escrever outro adapter. O `Elevador`, os estados e a
análise de demanda não mudam.
