// RESPONSÁVEL: Luís — Observer
package ui.console;

import java.util.List;
import java.util.stream.Collectors;

import domain.elevador.Requisicao;
import domain.elevador.SituacaoElevador;
import domain.elevador.TipoEvento;
import domain.observer.ElevadorObserver;

/**
 * Observer — ConcreteSubscriber. Desenha a caixa do PDF (itens i, j):
 * lista de requisições em cima, status e andar embaixo. A caixa cresce se o texto não couber.
 */
public class Painel implements ElevadorObserver {

    private static final int LARGURA_MINIMA = 16;

    private final Console console;

    public Painel(Console console) {
        this.console = console;
    }

    @Override
    public void atualizar(SituacaoElevador s) {
        // A porta não muda nada do que a caixa mostra.
        if (s.tipo() == TipoEvento.PORTA) {
            return;
        }
        String requisicoes = formatarRequisicoes(s.requisicoes());
        String situacao = "%-10s [ %d ]".formatted(s.status().getRotulo(), s.andarAtual());

        int largura = Math.max(LARGURA_MINIMA, Math.max(requisicoes.length(), situacao.length()));
        String borda = "+" + "-".repeat(largura + 2) + "+";
        String linha = "| %-" + largura + "s |";

        console.exibir(String.join("\n",
                borda,
                linha.formatted(requisicoes),
                borda,
                linha.formatted(situacao),
                borda));
    }

    private String formatarRequisicoes(List<Requisicao> r) {
        return r.stream()
                .map(x -> String.valueOf(x.andar()))
                .distinct()
                .collect(Collectors.joining("  "));
    }
}
