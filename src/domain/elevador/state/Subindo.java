package domain.elevador.state;

import domain.elevador.StatusElevador;

public class Subindo extends ElevadorState{

    @Override
    public StatusElevador obterStatus() {
        return StatusElevador.SUBINDO;
    }
}
