package domain.elevador;

/**
 * Pedido de parada. Chamadas da cabine não têm sentido (NENHUMA);
 * chamadas de pavimento são ↑ (SUBIR) ou ↓ (DESCER).
 * O Elevador, que conhece o prédio, valida o andar e a coerência entre origem e direção.
 */
public record Requisicao(int andar, Origem origem, Direcao direcao) {

    public static Requisicao daCabine(int andar) {
        return new Requisicao(andar, Origem.CABINE, Direcao.NENHUMA);
    }

    public static Requisicao doPavimento(int andar, Direcao direcao) {
        return new Requisicao(andar, Origem.PAVIMENTO, direcao);
    }
}
