package ui.console;

import java.util.List;
import java.util.stream.Collectors;

import domain.elevador.SituacaoElevador;
import domain.elevador.observer.ElevadorObserver;

public class Painel extends ElevadorObserver {

    private static final long TEMPO_QUADRO_MS = 2000;

    private static final String TEMPLATE = """
            +------------------+
            | %-16s |
            +------------------+
            | %-10s [ %d ] |
            +------------------+""";

    private final Console console;

    public Painel(Console console) {
        this.console = console;
    }

    @Override
    public void atualizar(SituacaoElevador situacao) {
        console.limpar();
        console.exibir(TEMPLATE.formatted(
                formatarRequisicoes(situacao.requisicoes()),
                situacao.status().getRotulo(),
                situacao.andarAtual()));
        console.pausar(TEMPO_QUADRO_MS);
    }

    private String formatarRequisicoes(List<Integer> requisicoes) {
        return requisicoes.stream()
                .map(String::valueOf)
                .collect(Collectors.joining("  "));
    }
}
