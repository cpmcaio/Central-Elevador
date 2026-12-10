// RESPONSÁVEL: Caio — Command
package domain.comando;

import java.util.Objects;

/** Command — ConcreteCommand. Botão abrir porta (item c). */
public class AbrirPortaCommand implements Comando {

    private final CentralDeComando central;

    public AbrirPortaCommand(CentralDeComando central) {
        this.central = Objects.requireNonNull(central, "central");
    }

    @Override
    public void executar() {
        throw new UnsupportedOperationException("TODO Caio");
    }
}
