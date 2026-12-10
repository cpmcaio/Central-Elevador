// RESPONSÁVEL: Caio — Command
package domain.comando;

import java.util.Objects;

/** Command — Invoker. Todo botão (andar, abrir, fechar, ↑, ↓) é um Botao com um Comando. */
public class Botao {

    private final String rotulo;
    private final Comando comando;

    public Botao(String rotulo, Comando comando) {
        this.rotulo = Objects.requireNonNull(rotulo, "rotulo");
        this.comando = Objects.requireNonNull(comando, "comando");
    }

    public void pressionar() {
        throw new UnsupportedOperationException("TODO Caio");
    }
}
