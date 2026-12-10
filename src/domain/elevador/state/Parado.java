package domain.elevador.state;

import domain.elevador.StatusElevador;

public class Parado extends ElevadorState{

    @Override
    public StatusElevador obterStatus() {
        return StatusElevador.PARADO;
    }
}
