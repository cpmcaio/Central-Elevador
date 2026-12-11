package domain.comando;

import java.util.Objects;

/** Command — Invoker. Conhece só a interface {@link Comando}; não sabe o que o comando faz. */
public class Botao {

    private final String rotulo;
    private final Comando comando;

    public Botao(String rotulo, Comando comando) {
        this.rotulo = Objects.requireNonNull(rotulo, "rotulo");
        this.comando = Objects.requireNonNull(comando, "comando");
    }

    public String getRotulo() {
        return rotulo;
    }

    public void pressionar() {
        comando.executar();
    }
}
