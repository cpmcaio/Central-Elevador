// RESPONSÁVEL: Luís — State
package domain.elevador;

/**
 * State — ConcreteState. Parado no andar, sempre de porta aberta (item e).
 * Com pendências: espera passosPortaAberta passos e parte. Abrir reinicia a espera;
 * fechar antecipa a partida. Sem pendências: fechar é ignorado (itens c, e, o).
 */
public class Parado extends ElevadorState {

    private int passosRestantes;

    public Parado(Elevador elevador) {
        super(elevador);
        // TODO Luís: valor inicial de passosRestantes (elevador.getParametros().passosPortaAberta()?)
    }

    @Override
    public void passo() {
        // TODO Luís
    }

    @Override
    public boolean abrirPorta() {
        throw new UnsupportedOperationException("TODO Luís");
    }

    @Override
    public boolean fecharPorta() {
        throw new UnsupportedOperationException("TODO Luís");
    }

    @Override
    public void aoEntrar() {
        // TODO Luís: abrir a porta e atender o andar
    }

    @Override
    public void aoSair() {
        // TODO Luís: fechar a porta
    }

    @Override
    public StatusElevador obterStatus() {
        return StatusElevador.PARADO;
    }
}
