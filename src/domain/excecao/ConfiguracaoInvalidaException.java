package domain.excecao;

/** Erro no config.csv ou em parâmetros do elevador. Interrompe a execução no início. */
public class ConfiguracaoInvalidaException extends ElevadorException {

    /** 0 quando o erro não vem de uma linha específica do arquivo. */
    private final int linha;

    public ConfiguracaoInvalidaException(String mensagem) {
        super(mensagem);
        this.linha = 0;
    }

    public ConfiguracaoInvalidaException(String mensagem, int linha) {
        super("linha " + linha + ": " + mensagem);
        this.linha = linha;
    }

    public int getLinha() {
        return linha;
    }
}
