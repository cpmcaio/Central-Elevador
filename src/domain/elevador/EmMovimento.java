// RESPONSÁVEL: Luís — State
package domain.elevador;

import java.util.Optional;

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
        Optional<Integer> destino = elevador.proximoDestino();
        if (destino.isEmpty()) {
            pararNoAndar();
            return;
        }
        int alvo = destino.get();
        if (chegouAoDestino(alvo)) {
            pararNoAndar();
            return;
        }

        Direcao sentido = escolherSentido(alvo);
        if (sentido != direcao()) {
            trocarSentido(sentido);
        }
        elevador.moverUmAndar(sentido);
        if (chegouAoDestino(alvo)) {
            pararNoAndar();
        }
    }

    @Override
    public boolean abrirPorta() {
        return false;
    }

    @Override
    public boolean fecharPorta() {
        return false;
    }

    protected abstract Direcao direcao();

    /** Regra de parada: está no andar de destino E há requisição ali. */
    private boolean chegouAoDestino(int destino) {
        return elevador.getAndarAtual() == destino && elevador.temRequisicaoNoAndarAtual();
    }

    /** Segue rumo ao destino. Se já está nele (extremo do SCAN sem requisição), inverte o sentido. */
    private Direcao escolherSentido(int destino) {
        int andar = elevador.getAndarAtual();
        if (destino > andar) {
            return Direcao.SUBIR;
        }
        if (destino < andar) {
            return Direcao.DESCER;
        }
        return direcao() == Direcao.SUBIR ? Direcao.DESCER : Direcao.SUBIR;
    }

    private void trocarSentido(Direcao sentido) {
        if (sentido == Direcao.SUBIR) {
            elevador.mudarEstado(new Subindo(elevador));
        } else {
            elevador.mudarEstado(new Descendo(elevador));
        }
    }

    private void pararNoAndar() {
        elevador.mudarEstado(new Parado(elevador));
    }
}
