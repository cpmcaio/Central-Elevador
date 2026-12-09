package patterns.state;

import model.StatusElevador;

public class Descendo extends ElevadorState{

    @Override
    public StatusElevador obterStatus() {
        return StatusElevador.DESCENDO;
    }
}
