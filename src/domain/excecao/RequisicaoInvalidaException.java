package domain.excecao;

/** Requisição incoerente: chamada da cabine com sentido, ou chamada de pavimento sem ↑ nem ↓. */
public class RequisicaoInvalidaException extends ElevadorException {

    public RequisicaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
