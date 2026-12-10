// RESPONSÁVEL: Igor — Memento
package domain.analise;

import java.util.List;
import java.util.Objects;

import domain.elevador.Elevador;
import domain.elevador.Elevador.Snapshot;
import domain.escalonamento.EstrategiaEscalonamento;

/**
 * Memento — Caretaker (item p). Salva o elevador real, restaura um gêmeo a partir
 * do mesmo Snapshot para cada estratégia e mede o percurso com um ColetorDeMetricas,
 * sem mover o elevador real. Guarda o Snapshot sem ler o conteúdo.
 */
public class AnalisadorDeDemanda {

    private static final int LIMITE_PASSOS = 1000;

    private final List<EstrategiaEscalonamento> estrategias;

    public AnalisadorDeDemanda(List<EstrategiaEscalonamento> estrategias) {
        this.estrategias = List.copyOf(Objects.requireNonNull(estrategias, "estrategias"));
    }

    public List<ResultadoAnalise> analisar(Elevador real) {
        throw new UnsupportedOperationException("TODO Igor");
    }

    public ResultadoAnalise recomendar(List<ResultadoAnalise> r) {
        throw new UnsupportedOperationException("TODO Igor");
    }

    private ResultadoAnalise simular(Elevador gemeo, Snapshot s, EstrategiaEscalonamento e) {
        throw new UnsupportedOperationException("TODO Igor");
    }
}
