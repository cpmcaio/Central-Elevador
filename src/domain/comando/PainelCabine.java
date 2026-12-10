// RESPONSÁVEL: Caio — Command
package domain.comando;

import java.util.Map;

/**
 * Painel de botões da cabine (itens b, c). Andar sem botão →
 * BotaoInexistenteException.
 */
public class PainelCabine {

    private final Map<Integer, Botao> botoesAndar;
    private final Botao botaoAbrir;
    private final Botao botaoFechar;

    public PainelCabine(Map<Integer, Botao> botoesAndar, Botao botaoAbrir, Botao botaoFechar) {
        this.botoesAndar = Map.copyOf(botoesAndar);
        this.botaoAbrir = botaoAbrir;
        this.botaoFechar = botaoFechar;
    }

    public void pressionarAndar(int andar) {
        throw new UnsupportedOperationException("TODO Caio");
    }

    public void pressionarAbrir() {
        throw new UnsupportedOperationException("TODO Caio");
    }

    public void pressionarFechar() {
        throw new UnsupportedOperationException("TODO Caio");
    }
}
