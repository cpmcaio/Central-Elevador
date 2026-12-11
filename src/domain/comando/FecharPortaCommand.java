package domain.comando;

public class FecharPortaCommand implements Comando {

    private final CentralDeComando central;

    public FecharPortaCommand(CentralDeComando central) {
        this.central = central;
    }

    @Override
    public void executar() {
        central.fecharPorta();
    }
}
