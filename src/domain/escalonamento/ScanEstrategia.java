// RESPONSÁVEL: Caio — Strategy
package domain.escalonamento;

import java.util.List;
import java.util.Optional;

import domain.elevador.Direcao;
import domain.elevador.Requisicao;

/** Strategy — ConcreteStrategy. SCAN — vai ao extremo antes de inverter; ignora o sentido das chamadas externas. */
public class ScanEstrategia implements EstrategiaEscalonamento {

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
