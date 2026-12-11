package domain.elevador;

import java.util.Objects;

/**
 * State — o que o elevador faz AGORA (itens d, e, f, g, h, o).
 * Cada estado conhece o contexto (Elevador) e dispara as próprias transições
 * com elevador.mudarEstado(...). Fica no mesmo pacote do Elevador para usar
 * os métodos package-private (~ no diagrama).
 */
public abstract class ElevadorState {

    protected final Elevador elevador;

    protected ElevadorState(Elevador elevador) {
        this.elevador = Objects.requireNonNull(elevador, "elevador");
    }

    /** Um tique da simulação. */
    public abstract void passo();

    /** Botão abrir porta. Padrão: ignorado. */
    public boolean abrirPorta() {
        return false;
    }

    /** Botão fechar porta. Padrão: ignorado. */
    public boolean fecharPorta() {
        return false;
    }

    /** Se o estado aceita novas requisições. Padrão: aceita. */
    public boolean aceitarRequisicao(Requisicao r) {
        return true;
    }

    /** Chamado pelo Elevador logo depois de trocar para este estado. */
    public void aoEntrar() {
    }

    /** Chamado pelo Elevador logo antes de trocar para outro estado. */
    public void aoSair() {
    }

    public abstract StatusElevador obterStatus();

    /** Tipo do evento notificado quando o elevador entra neste estado. */
    public abstract TipoEvento eventoDeEntrada();
}
