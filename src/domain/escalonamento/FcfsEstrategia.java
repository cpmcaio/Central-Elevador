// RESPONSÁVEL: Caio — Strategy
package domain.escalonamento;

import java.util.List;
import java.util.Optional;

import domain.elevador.Direcao;
import domain.elevador.Requisicao;

/** Strategy — ConcreteStrategy. FCFS — atende na ordem de chegada. */
public class FcfsEstrategia implements EstrategiaEscalonamento {

    @Override
    public String nome() {
        return "FCFS";
    }

    /** O destino é o andar da requisição mais antiga: a primeira da lista. */
    @Override
    public Optional<Integer> proximoDestino(int andarAtual, Direcao sentido, int ultimoAndar,
            List<Requisicao> pendentes) {
        if (pendentes.isEmpty()) {
            return Optional.empty();
        }
        Requisicao primeira = pendentes.get(0);
        return Optional.of(primeira.andar());
    }
}
