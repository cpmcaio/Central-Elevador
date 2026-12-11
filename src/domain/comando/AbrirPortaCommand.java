package domain.comando;

import java.util.Objects;

public class AbrirPortaCommand implements Comando {

    private final CentralDeComando central;

    public AbrirPortaCommand(CentralDeComando central) {
        this.central = Objects.requireNonNull(central, "central");
    }

    @Override
    public void executar() {
        central.abrirPorta();
    }
}
