// RESPONSÁVEL: Caio — Command
package domain.comando;

import domain.excecao.BotaoInexistenteException;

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
        pressionar(botaoSubir, "botão ↑");
    }

    public void pressionarDescer() {
        pressionar(botaoDescer, "botão ↓");
    }

    private void pressionar(Botao botao, String descricao) {
        if (botao == null) {
            throw new BotaoInexistenteException("Não existe " + descricao + " no andar " + andar);
        }
        botao.pressionar();
    }
}
