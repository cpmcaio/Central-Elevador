package domain.comando;

import java.util.List;

import domain.excecao.BotaoInexistenteException;

public class PainelCabine {

    private final List<Botao> botoesAndar;
    private final Botao botaoAbrir;
    private final Botao botaoFechar;

    public PainelCabine(List<Botao> botoesAndar, Botao botaoAbrir, Botao botaoFechar) {
        this.botoesAndar = List.copyOf(botoesAndar);
        this.botaoAbrir = botaoAbrir;
        this.botaoFechar = botaoFechar;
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
