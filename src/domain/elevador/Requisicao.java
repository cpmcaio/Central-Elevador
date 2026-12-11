package domain.elevador;

import java.util.Objects;

import domain.excecao.AndarInvalidoException;

/**
 * Pedido de parada. Chamadas da cabine não têm sentido (NENHUMA);
 * chamadas de pavimento são ↑ (SUBIR) ou ↓ (DESCER).
 * O limite superior do andar é verificado pelo Elevador, que conhece o prédio.
 */
public record Requisicao(int andar, Origem origem, Direcao direcao) {

    public static Requisicao daCabine(int andar) {
        return new Requisicao(andar, Origem.CABINE, Direcao.NENHUMA);
    }

    public static Requisicao doPavimento(int andar, Direcao direcao) {
        return new Requisicao(andar, Origem.PAVIMENTO, direcao);
    }
}
