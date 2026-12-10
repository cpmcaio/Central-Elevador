package domain.elevador;

import java.util.List;
import java.util.Objects;

/** Evento enviado aos observers (Observer): uma fotografia imutável do elevador. */
public record SituacaoElevador(TipoEvento tipo, StatusElevador status, int andarAtual, StatusPorta porta,
        List<Requisicao> requisicoes) {

    public SituacaoElevador {
        Objects.requireNonNull(tipo, "tipo");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(porta, "porta");
        requisicoes = List.copyOf(requisicoes);
    }
}
