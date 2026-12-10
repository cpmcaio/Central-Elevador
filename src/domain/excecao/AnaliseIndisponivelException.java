package domain.excecao;

/** Análise de demanda impossível: elevador em emergência, simulação sem fim ou sem análise prévia. */
public class AnaliseIndisponivelException extends ElevadorException {

    public AnaliseIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
