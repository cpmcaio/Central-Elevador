package domain.excecao;

/** Botão que não existe no painel: andar fora do prédio, ↓ no térreo, ↑ no topo. */
public class BotaoInexistenteException extends ElevadorException {

    public BotaoInexistenteException(String mensagem) {
        super(mensagem);
    }
}
