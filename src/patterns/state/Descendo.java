package patterns.state;

import domain.StatusElevador;

public class Descendo extends ElevadorState{

    @Override
    public StatusElevador obterStatus() {
        return StatusElevador.DESCENDO;
    }
}
