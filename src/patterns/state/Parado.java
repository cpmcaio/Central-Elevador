package patterns.state;

import model.StatusElevador;

public class Parado extends ElevadorState{

    @Override
    public StatusElevador obterStatus() {
        return StatusElevador.PARADO;
    }
}
