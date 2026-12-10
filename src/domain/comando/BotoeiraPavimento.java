// RESPONSÁVEL: Caio — Command
package domain.comando;

/**
 * Botoeira de um pavimento (item k). O térreo não tem ↓ e o topo não tem ↑:
 * o botão ausente é null e pressioná-lo → BotaoInexistenteException.
 */
public class BotoeiraPavimento {

    private final int andar;
    private final Botao botaoSubir;
    private final Botao botaoDescer;

    public BotoeiraPavimento(int andar, Botao botaoSubir, Botao botaoDescer) {
        this.andar = andar;
        this.botaoSubir = botaoSubir;
        this.botaoDescer = botaoDescer;
    }

    public void pressionarSubir() {
        throw new UnsupportedOperationException("TODO Caio");
    }

    public void pressionarDescer() {
        throw new UnsupportedOperationException("TODO Caio");
    }
}
