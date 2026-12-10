// RESPONSÁVEL: Luís — State
package domain.elevador;

/** State — ConcreteState. */
public class Subindo extends EmMovimento {

    public Subindo(Elevador elevador) {
        super(elevador);
    }

    @Override
    protected Direcao direcao() {
        throw new UnsupportedOperationException("TODO Luís");
    }

    @Override
    public StatusElevador obterStatus() {
        return StatusElevador.SUBINDO;
    }
}
