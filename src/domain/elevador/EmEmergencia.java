// RESPONSÁVEL: Igor — State + Adapter (emergência)
package domain.elevador;

/**
 * State — ConcreteState. Cancela as requisições, segue para andarRetorno
 * (ou andarAlternativo, se o retorno está entre os andares afetados), abre a porta,
 * recusa requisições e volta a Parado quando o alarme normaliza.
 */
public class EmEmergencia extends ElevadorState {

    private int destino;

    public EmEmergencia(Elevador elevador) {
        super(elevador);
    }

    @Override
    public void passo() {
        // TODO Igor
    }

    @Override
    public boolean aceitarRequisicao(Requisicao r) {
        throw new UnsupportedOperationException("TODO Igor");
    }

    @Override
    public void aoEntrar() {
        // TODO Igor: cancelar requisições e escolher o destino
    }

    @Override
    public StatusElevador obterStatus() {
        return StatusElevador.EMERGENCIA;
    }
}
