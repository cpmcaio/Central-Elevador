package domain.elevador.state;

import domain.elevador.StatusElevador;

public class Descendo extends ElevadorState{

    @Override
    public StatusElevador obterStatus() {
        return StatusElevador.DESCENDO;
    }
}
