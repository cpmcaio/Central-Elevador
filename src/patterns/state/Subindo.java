package patterns.state;

import domain.StatusElevador;

public class Subindo extends ElevadorState{

    @Override
    public StatusElevador obterStatus() {
        return StatusElevador.SUBINDO;
    }
}
