// RESPONSÁVEL: Luís — State
package domain.elevador;

/**
 * Base dos estados em movimento. passo() anda 1 andar e consulta a estratégia:
 * passo() → elevador.proximoDestino() → estrategia.proximoDestino(...).
 * Para só se andar == destino E há requisição ali. No extremo do SCAN sem requisição,
 * inverte sem abrir. Abrir e fechar a porta são ignorados em movimento.
 */
public abstract class EmMovimento extends ElevadorState {

    protected EmMovimento(Elevador elevador) {
        super(elevador);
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

    protected abstract Direcao direcao();
}
