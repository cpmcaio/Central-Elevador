package patterns.state;

import model.StatusElevador;

public class Subindo extends ElevadorState{

    @Override
    public StatusElevador obterStatus() {
        return StatusElevador.SUBINDO;
    }
}
