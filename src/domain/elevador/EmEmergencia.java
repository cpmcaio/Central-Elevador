// RESPONSÁVEL: Igor — State + Adapter (emergência)
package domain.elevador;

/**
 * State — ConcreteState. Cancela as requisições, segue para andarRetorno
 * (ou andarAlternativo, se o retorno está entre os andares afetados), abre a porta,
 * recusa requisições e volta a Parado quando o alarme normaliza.
 * A entrada neste estado é feita pelo Elevador.passo(), que consulta o sensor.
 */
public class EmEmergencia extends ElevadorState {

    private int destino;

    public EmEmergencia(Elevador elevador) {
        super(elevador);
    }

    @Override
    public void passo() {
        // O fogo pode se espalhar: enquanto o alarme dura, o destino é reavaliado a cada passo.
        if (elevador.sensorEmAlarme()) {
            int novoDestino = escolherDestino();
            if (novoDestino != destino) {
                destino = novoDestino;
                if (elevador.getAndarAtual() != destino) {
                    // Pode estar parado de porta aberta no destino antigo: fecha antes de andar (item g).
                    elevador.fecharPortaInterna();
                }
            }
        }

        int andar = elevador.getAndarAtual();
        if (andar != destino) {
            elevador.moverUmAndar(andar < destino ? Direcao.SUBIR : Direcao.DESCER);
            if (elevador.getAndarAtual() == destino) {
                elevador.abrirPortaInterna();
            }
            return;
        }

        if (!elevador.sensorEmAlarme()) {
            elevador.mudarEstado(new Parado(elevador));
        }
    }

    /** Durante a emergência nenhuma chamada é aceita, nem da cabine nem dos pavimentos. */
    @Override
    public boolean aceitarRequisicao(Requisicao r) {
        return false;
    }

    @Override
    public void aoEntrar() {
        elevador.cancelarRequisicoes();
        destino = escolherDestino();
        // Não depende do estado anterior ter fechado a porta (Parado.aoSair).
        if (elevador.getAndarAtual() == destino) {
            elevador.abrirPortaInterna();
        } else {
            elevador.fecharPortaInterna();
        }
    }

    @Override
    public StatusElevador obterStatus() {
        return StatusElevador.EMERGENCIA;
    }

    @Override
    public TipoEvento eventoDeEntrada() {
        return TipoEvento.EMERGENCIA;
    }

    /**
     * Andar de retorno; se ele está afetado, o alternativo.
     * Se os dois estão afetados, mantém o alternativo: é o único destino seguro
     * configurado pelo prédio, e trocar de destino a cada passo faria o elevador oscilar
     * sem nunca abrir a porta. A decisão final fica com a brigada de incêndio.
     */
    private int escolherDestino() {
        ParametrosElevador p = elevador.getParametros();
        if (elevador.andaresAfetados().contains(p.andarRetorno())) {
            return p.andarAlternativo();
        }
        return p.andarRetorno();
    }
}
