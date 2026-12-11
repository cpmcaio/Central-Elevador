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
 * A abertura e o fechamento da porta aparecem numa linha separada.
 */
public class Painel implements ElevadorObserver {

    private static final int LARGURA_MINIMA = 16;

    private final Console console;

    public Painel(Console console) {
        this.console = console;
    }

    @Override
    public void atualizar(SituacaoElevador s) {
        // A porta não faz parte da caixa do PDF: aparece numa linha própria (itens e, g, h, j).
        if (s.tipo() == TipoEvento.PORTA) {
            console.exibir("  Porta: " + s.porta().getRotulo());
            return;
        }
        // A caixa só é desenhada quando muda o que o PDF pede nela (itens i, j): a fila (REQUISICAO),
        // o andar (DESLOCAMENTO), a chegada (CHEGADA) ou a emergência (EMERGENCIA).
        // PARTIDA e ESTRATEGIA repetiriam a mesma fila no mesmo andar.
        if (s.tipo() == TipoEvento.PARTIDA || s.tipo() == TipoEvento.ESTRATEGIA) {
            return;
        }
        String requisicoes = formatarRequisicoes(s.requisicoes());
        String situacao = formatarSituacao(s);
        console.exibir(desenharCaixa(requisicoes, situacao));
    }

    private String formatarSituacao(SituacaoElevador s) {
        return "%-10s [ %d ]".formatted(s.status().getRotulo(), s.andarAtual());
    }

    /** Monta a caixa; a largura cresce se algum dos dois textos não couber. */
    private String desenharCaixa(String requisicoes, String situacao) {
        int largura = Math.max(LARGURA_MINIMA, Math.max(requisicoes.length(), situacao.length()));
        String borda = "+" + "-".repeat(largura + 2) + "+";
        String linha = "| %-" + largura + "s |";

        return String.join("\n",
                borda,
                linha.formatted(requisicoes),
                borda,
                linha.formatted(situacao),
                borda);
    }

    private String formatarRequisicoes(List<Requisicao> r) {
        return r.stream()
                .map(x -> String.valueOf(x.andar()))
                .distinct()
                .collect(Collectors.joining("  "));
    }
}
