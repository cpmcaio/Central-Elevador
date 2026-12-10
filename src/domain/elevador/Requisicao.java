package domain.elevador;

import java.util.Objects;

import domain.excecao.AndarInvalidoException;

/**
 * Pedido de parada. Chamadas da cabine não têm sentido (NENHUMA);
 * chamadas de pavimento são ↑ (SUBIR) ou ↓ (DESCER).
 * O limite superior do andar é verificado pelo Elevador, que conhece o prédio.
 */
public record Requisicao(int andar, Origem origem, Direcao direcao) {

    public Requisicao {
        if (andar < 0) {
            throw new AndarInvalidoException("Andar inválido: " + andar);
        }
        Objects.requireNonNull(origem, "origem");
        Objects.requireNonNull(direcao, "direcao");
        if (origem == Origem.CABINE && direcao != Direcao.NENHUMA) {
            throw new IllegalArgumentException("Requisição de cabine não tem sentido: " + direcao);
        }
        if (origem == Origem.PAVIMENTO && direcao == Direcao.NENHUMA) {
            throw new IllegalArgumentException("Requisição de pavimento exige SUBIR ou DESCER");
        }
    }
}
