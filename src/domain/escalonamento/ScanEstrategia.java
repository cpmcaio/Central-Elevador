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
        return "SCAN";
    }

    /**
     * Segue no sentido atual (parado conta como subir) e inverte ao chegar num extremo.
     * O destino é a requisição mais próxima à frente. Se não houver nenhuma, é o extremo
     * desse sentido, mesmo sem requisição lá: o estado inverte ao chegar, sem abrir a porta.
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

        // procura a requisição mais próxima à frente, no sentido da varredura
        boolean achou = false;
        int maisProximo = 0;
        for (Requisicao r : pendentes) {
            int andar = r.andar();
            boolean estaAFrente = subindo ? andar >= andarAtual : andar <= andarAtual;
            if (estaAFrente) {
                boolean ehMaisProximo = distancia(andar, andarAtual) < distancia(maisProximo, andarAtual);
                if (!achou || ehMaisProximo) {
                    maisProximo = andar;
                    achou = true;
                }
            }
        }

        if (achou) {
            return Optional.of(maisProximo);
        }
        // nada à frente: vai ao extremo
        if (subindo) {
            return Optional.of(ultimoAndar);
        }
        return Optional.of(0);
    }

    /** Quantos andares separam os dois andares. */
    private int distancia(int andarA, int andarB) {
        if (andarA > andarB) {
            return andarA - andarB;
        }
        return andarB - andarA;
    }
}
