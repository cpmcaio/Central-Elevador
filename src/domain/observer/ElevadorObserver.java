package domain.observer;

import domain.elevador.SituacaoElevador;

/** Observer — Subscriber. Recebe cada mudança do Elevador (Publisher). */
public interface ElevadorObserver {

    void atualizar(SituacaoElevador s);
}
