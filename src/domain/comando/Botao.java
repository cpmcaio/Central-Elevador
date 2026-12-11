package domain.comando;

public class Botao {

    private final String rotulo;
    private final Comando comando;

    public Botao(String rotulo, Comando comando) {
        this.rotulo = rotulo;
        this.comando = comando;
    }

    public String getRotulo() {
        return rotulo;
    }

    public void pressionar() {
        comando.executar();
    }
}
