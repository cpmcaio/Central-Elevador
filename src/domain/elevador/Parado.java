// RESPONSÁVEL: Luís — State
package domain.elevador;

import java.util.Optional;

/**
 * State — ConcreteState. Parado no andar, sempre de porta aberta (item e).
 * Com pendências: espera passosPortaAberta passos e parte. Abrir reinicia a espera;
 * fechar antecipa a partida. Sem pendências: fechar é ignorado (itens c, e, o).
 */
public class Parado extends ElevadorState {

    private int passosRestantes;

    public Parado(Elevador elevador) {
        super(elevador);
        this.passosRestantes = elevador.getParametros().passosPortaAberta();
    }

    @Override
    public void passo() {
        if (!elevador.temPendencias()) {
            return;
        }
        if (passosRestantes > 0) {
            passosRestantes--;
            return;
        }
        Optional<Integer> destino = elevador.proximoDestino();
        if (destino.isEmpty()) {
            return;
        }
        int andar = elevador.getAndarAtual();
        if (destino.get() > andar) {
            elevador.mudarEstado(new Subindo(elevador));
        } else if (destino.get() < andar) {
            elevador.mudarEstado(new Descendo(elevador));
        } else {
            // Chamada para o andar em que já está: atende e recomeça a espera.
            elevador.atenderAndarAtual();
            passosRestantes = elevador.getParametros().passosPortaAberta();
        }
    }

    @Override
    public boolean abrirPorta() {
        passosRestantes = elevador.getParametros().passosPortaAberta();
        return true;
    }

    @Override
    public boolean fecharPorta() {
        if (!elevador.temPendencias()) {
            return false;
        }
        passosRestantes = 0;
        return true;
    }

    @Override
    public void aoEntrar() {
        passosRestantes = elevador.getParametros().passosPortaAberta();
        elevador.abrirPortaInterna();
        elevador.atenderAndarAtual();
    }

    @Override
    public void aoSair() {
        elevador.fecharPortaInterna();
    }

    @Override
    public StatusElevador obterStatus() {
        return StatusElevador.PARADO;
    }

    @Override
    public TipoEvento eventoDeEntrada() {
        return TipoEvento.CHEGADA;
    }
}
