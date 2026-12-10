package domain.elevador;

import java.util.List;

public record SituacaoElevador(StatusElevador status, int andarAtual, List<Integer> requisicoes) {

    public SituacaoElevador {
        requisicoes = List.copyOf(requisicoes);
    }
}
