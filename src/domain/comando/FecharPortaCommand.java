// RESPONSÁVEL: Caio — Command
package domain.comando;

import java.util.Objects;

/** Command — ConcreteCommand. Botão fechar porta (item c). */
public class FecharPortaCommand implements Comando {

    private final CentralDeComando central;

    public FecharPortaCommand(CentralDeComando central) {
        this.central = Objects.requireNonNull(central, "central");
    }

    @Override
    public void executar() {
        throw new UnsupportedOperationException("TODO Caio");
    }
}
