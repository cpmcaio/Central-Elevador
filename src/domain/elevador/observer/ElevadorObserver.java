package domain.elevador.observer;

import domain.elevador.SituacaoElevador;

public abstract class ElevadorObserver {
    public abstract void atualizar(SituacaoElevador situacao);
}
