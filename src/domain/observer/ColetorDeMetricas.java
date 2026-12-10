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
        // TODO Luís
    }

    public void zerar() {
        // TODO Luís
    }

    public int getPavimentos() {
        return 0; // TODO Luís
    }

    public int getParadas() {
        return 0; // TODO Luís
    }
}
