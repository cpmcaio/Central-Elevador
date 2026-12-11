package domain.comando;

import java.util.Objects;

public class FecharPortaCommand implements Comando {

    private final CentralDeComando central;

    public FecharPortaCommand(CentralDeComando central) {
        this.central = Objects.requireNonNull(central, "central");
    }

    @Override
    public void executar() {
        central.fecharPorta();
    }
}
