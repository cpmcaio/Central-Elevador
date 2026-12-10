package domain.excecao;

/** Andar fora do intervalo 0..ultimoAndar do prédio. */
public class AndarInvalidoException extends ElevadorException {

    public AndarInvalidoException(String mensagem) {
        super(mensagem);
    }
}
