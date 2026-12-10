// RESPONSÁVEL: Luís — State
package domain.elevador;

/** State — ConcreteState. */
public class Descendo extends EmMovimento {

    public Descendo(Elevador elevador) {
        super(elevador);
    }

    @Override
    protected Direcao direcao() {
        throw new UnsupportedOperationException("TODO Luís");
    }

    @Override
    public StatusElevador obterStatus() {
        return StatusElevador.DESCENDO;
    }
}
