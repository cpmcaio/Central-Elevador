// RESPONSÁVEL: Caio — Strategy
package domain.escalonamento;

import java.util.List;
import java.util.Optional;

import domain.elevador.Direcao;
import domain.elevador.Requisicao;

/** Strategy — ConcreteStrategy. SSTF — menor distância; empate: sentido atual (parado conta como subir). */
public class SstfEstrategia implements EstrategiaEscalonamento {

    @Override
    public String nome() {
        throw new UnsupportedOperationException("TODO Caio");
    }

    @Override
    public Optional<Integer> proximoDestino(int andarAtual, Direcao sentido, int ultimoAndar,
            List<Requisicao> pendentes) {
        throw new UnsupportedOperationException("TODO Caio");
    }
}
