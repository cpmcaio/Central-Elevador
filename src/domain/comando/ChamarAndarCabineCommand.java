// RESPONSÁVEL: Caio — Command
package domain.comando;

import java.util.Objects;

/** Command — ConcreteCommand. Botão de andar da cabine: registra Requisicao(andar, CABINE, NENHUMA). */
public class ChamarAndarCabineCommand implements Comando {

    private final CentralDeComando central;
    private final int andar;

    public ChamarAndarCabineCommand(CentralDeComando central, int andar) {
        this.central = Objects.requireNonNull(central, "central");
        this.andar = andar;
    }

    @Override
    public void executar() {
        throw new UnsupportedOperationException("TODO Caio");
    }
}
