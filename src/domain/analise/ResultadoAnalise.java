package domain.analise;

import java.util.Objects;

/** Resultado de uma estratégia simulada pelo AnalisadorDeDemanda (item p). */
public record ResultadoAnalise(String estrategia, int pavimentos, int paradas) {

    public ResultadoAnalise {
        Objects.requireNonNull(estrategia, "estrategia");
        if (pavimentos < 0 || paradas < 0) {
            throw new IllegalArgumentException("Métricas não podem ser negativas");
        }
    }
}
