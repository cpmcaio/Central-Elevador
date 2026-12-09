package patterns.state;

import domain.StatusElevador;

public class Parado extends ElevadorState{

    @Override
    public StatusElevador obterStatus() {
        return StatusElevador.PARADO;
    }
}
