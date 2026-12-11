package domain.comando;

import java.util.List;
import java.util.Objects;

import domain.excecao.BotaoInexistenteException;

/** Painel da cabine (itens b, c): um botão por andar e os botões abrir e fechar porta. */
public class PainelCabine {

    private final List<Botao> botoesAndar;
    private final Botao botaoAbrir;
    private final Botao botaoFechar;

    public PainelCabine(List<Botao> botoesAndar, Botao botaoAbrir, Botao botaoFechar) {
        this.botoesAndar = List.copyOf(botoesAndar);
        this.botaoAbrir = Objects.requireNonNull(botaoAbrir, "botaoAbrir");
        this.botaoFechar = Objects.requireNonNull(botaoFechar, "botaoFechar");
    }

    public void pressionarAndar(int andar) {
        if (andar < 0 || andar >= botoesAndar.size()) {
            throw new BotaoInexistenteException("Não existe botão para o andar " + andar + " na cabine");
        }
        botoesAndar.get(andar).pressionar();
    }

    public void pressionarAbrir() {
        botaoAbrir.pressionar();
    }

    public void pressionarFechar() {
        botaoFechar.pressionar();
    }
}
