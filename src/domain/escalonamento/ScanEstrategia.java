// RESPONSÁVEL: Caio — Strategy
package domain.escalonamento;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.IntStream;

import domain.elevador.Direcao;
import domain.elevador.Requisicao;

/** Strategy — ConcreteStrategy. SCAN — vai ao extremo antes de inverter; ignora o sentido das chamadas externas. */
public class ScanEstrategia implements EstrategiaEscalonamento {

    @Override
    public String nome() {
        return "SCAN";
    }

    /**
     * Com o sentido efetivo (inverte ao chegar num extremo; parado conta como subir), o destino é a
     * requisição mais próxima à frente. Sem requisição à frente, o destino é o extremo desse sentido,
     * mesmo sem requisição lá: o estado inverte ao chegar sem abrir a porta.
     */
    @Override
    public Optional<Integer> proximoDestino(int andarAtual, Direcao sentido, int ultimoAndar,
            List<Requisicao> pendentes) {
        if (pendentes.isEmpty()) {
            return Optional.empty();
        }

        boolean subindo = sentido != Direcao.DESCER;
        if (andarAtual >= ultimoAndar) {
            subindo = false;
        } else if (andarAtual <= 0) {
            subindo = true;
        }

        IntStream andares = pendentes.stream().mapToInt(Requisicao::andar);
        OptionalInt aFrente = subindo
                ? andares.filter(a -> a >= andarAtual).min()
                : andares.filter(a -> a <= andarAtual).max();

        return Optional.of(aFrente.orElse(subindo ? ultimoAndar : 0));
    }
}
