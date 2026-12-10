// RESPONSÁVEL: Luís — Observer
package ui.console;

import java.util.List;

import domain.elevador.Requisicao;
import domain.elevador.SituacaoElevador;
import domain.observer.ElevadorObserver;

/**
 * Observer — ConcreteSubscriber. Desenha a caixa do PDF (itens i, j):
 * lista de requisições em cima, status e andar embaixo.
 */
public class Painel implements ElevadorObserver {

    /** Modelo da versão anterior (feat/state-observer), mantido como ponto de partida. */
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
    public void atualizar(SituacaoElevador s) {
        // TODO Luís
    }

    private String formatarRequisicoes(List<Requisicao> r) {
        throw new UnsupportedOperationException("TODO Luís");
    }
}
