package domain.comando;

public class AbrirPortaCommand implements Comando {

    private final CentralDeComando central;

    public AbrirPortaCommand(CentralDeComando central) {
        this.central = central;
    }

    @Override
    public void executar() {
        central.abrirPorta();
    }
}
