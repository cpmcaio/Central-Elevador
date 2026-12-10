package domain.excecao;

/**
 * Raiz das exceções do domínio. Não verificada: o domínio só lança;
 * quem decide o que mostrar é o Simulador (ou o Main, na leitura dos CSV).
 */
public class ElevadorException extends RuntimeException {

    public ElevadorException(String mensagem) {
        super(mensagem);
    }

    public ElevadorException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
