// RESPONSÁVEL: Caio — Strategy
package domain.escalonamento;

import java.util.List;
import java.util.Optional;

import domain.elevador.Direcao;
import domain.elevador.Requisicao;

/** Strategy — ConcreteStrategy. SSTF — vai à requisição mais próxima; empate: prefere o sentido atual (parado conta como subir). */
public class SstfEstrategia implements EstrategiaEscalonamento {

    @Override
    public String nome() {
        return "SSTF";
    }

    @Override
    public Optional<Integer> proximoDestino(int andarAtual, Direcao sentido, int ultimoAndar,
            List<Requisicao> pendentes) {
        if (pendentes.isEmpty()) {
            return Optional.empty();
        }

        boolean preferirDescer = sentido == Direcao.DESCER;
        int melhorAndar = pendentes.get(0).andar();

        for (Requisicao r : pendentes) {
            int andar = r.andar();
            int distancia = distancia(andar, andarAtual);
            int melhorDistancia = distancia(melhorAndar, andarAtual);

            if (distancia < melhorDistancia) {
                melhorAndar = andar;
            } else if (distancia == melhorDistancia && andar != melhorAndar) {
                // empate entre um andar acima e um abaixo: fica o do sentido atual
                boolean andarEstaAbaixo = andar < andarAtual;
                if (andarEstaAbaixo == preferirDescer) {
                    melhorAndar = andar;
                }
            }
        }
        return Optional.of(melhorAndar);
    }

    /** Quantos andares separam os dois andares. */
    private int distancia(int andarA, int andarB) {
        if (andarA > andarB) {
            return andarA - andarB;
        }
        return andarB - andarA;
    }
}
