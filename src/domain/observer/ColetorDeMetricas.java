// RESPONSÁVEL: Luís — Observer
package domain.observer;

import domain.elevador.SituacaoElevador;

/**
 * Observer — ConcreteSubscriber. Conta pavimentos percorridos (DESLOCAMENTO)
 * e paradas (CHEGADA). Usado no cenário e pelo AnalisadorDeDemanda.
 */
public class ColetorDeMetricas implements ElevadorObserver {

    private int pavimentos;
    private int paradas;

    @Override
    public void atualizar(SituacaoElevador s) {
        switch (s.tipo()) {
            case DESLOCAMENTO -> pavimentos++;
            case CHEGADA -> paradas++;
            default -> { }
        }
    }

    public void zerar() {
        pavimentos = 0;
        paradas = 0;
    }

    public int getPavimentos() {
        return pavimentos;
    }

    public int getParadas() {
        return paradas;
    }
}
