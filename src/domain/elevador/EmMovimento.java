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
            elevador.mudarEstado(new Parado(elevador));
            return;
        }
        int andar = elevador.getAndarAtual();
        if (destino.get() == andar && elevador.temRequisicaoNoAndarAtual()) {
            elevador.mudarEstado(new Parado(elevador));
            return;
        }

        // Sentido a seguir: rumo ao destino; se já está nele (extremo do SCAN sem requisição), inverte.
        Direcao sentido;
        if (destino.get() > andar) {
            sentido = Direcao.SUBIR;
        } else if (destino.get() < andar) {
            sentido = Direcao.DESCER;
        } else {
            sentido = direcao() == Direcao.SUBIR ? Direcao.DESCER : Direcao.SUBIR;
        }
        if (sentido != direcao()) {
            elevador.mudarEstado(sentido == Direcao.SUBIR ? new Subindo(elevador) : new Descendo(elevador));
        }

        elevador.moverUmAndar(sentido);
        if (elevador.getAndarAtual() == destino.get() && elevador.temRequisicaoNoAndarAtual()) {
            elevador.mudarEstado(new Parado(elevador));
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

    @Override
    public TipoEvento eventoDeEntrada() {
        return TipoEvento.PARTIDA;
    }

    protected abstract Direcao direcao();
}
