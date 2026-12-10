// RESPONSÁVEL: Caio — Command
package domain.comando;

import java.util.Objects;

import domain.elevador.Direcao;

/** Command — ConcreteCommand. Botão ↑/↓ do pavimento: registra Requisicao(andar, PAVIMENTO, direcao). */
public class ChamadaPavimentoCommand implements Comando {

    private final CentralDeComando central;
    private final int andar;
    private final Direcao direcao;

    public ChamadaPavimentoCommand(CentralDeComando central, int andar, Direcao direcao) {
        this.central = Objects.requireNonNull(central, "central");
        this.andar = andar;
        this.direcao = Objects.requireNonNull(direcao, "direcao");
    }

    @Override
    public void executar() {
        throw new UnsupportedOperationException("TODO Caio");
    }
}
