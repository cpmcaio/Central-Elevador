package domain.excecao;

/** Linha malformada em um arquivo de cenário (ação desconhecida, argumento errado). */
public class CenarioInvalidoException extends ElevadorException {

    private final int linha;

    public CenarioInvalidoException(String mensagem, int linha) {
        super("linha " + linha + ": " + mensagem);
        this.linha = linha;
    }

    public int getLinha() {
        return linha;
    }
}
