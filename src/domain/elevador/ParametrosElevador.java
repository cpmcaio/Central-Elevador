package domain.elevador;

import domain.excecao.ConfiguracaoInvalidaException;

/**
 * Parâmetros fixos do elevador, definidos na criação (item a).
 *
 * @param ultimoAndar       andar mais alto; o térreo é 0 (item c)
 * @param passosPortaAberta passos que o elevador espera parado, de porta aberta, antes de partir
 * @param andarRetorno      andar para onde vai em emergência
 * @param andarAlternativo  usado quando o andar de retorno está entre os afetados pelo alarme
 */
public record ParametrosElevador(int ultimoAndar, int passosPortaAberta, int andarRetorno, int andarAlternativo) {

    public ParametrosElevador {
        if (ultimoAndar < 1) {
            throw new ConfiguracaoInvalidaException("ultimoAndar deve ser >= 1 (recebido " + ultimoAndar + ")");
        }
        if (passosPortaAberta < 0) {
            throw new ConfiguracaoInvalidaException(
                    "passosPortaAberta deve ser >= 0 (recebido " + passosPortaAberta + ")");
        }
        exigirDentroDoPredio("andarRetorno", andarRetorno, ultimoAndar);
        exigirDentroDoPredio("andarAlternativo", andarAlternativo, ultimoAndar);
    }

    private static void exigirDentroDoPredio(String nome, int andar, int ultimoAndar) {
        if (andar < 0 || andar > ultimoAndar) {
            throw new ConfiguracaoInvalidaException(
                    nome + " deve estar entre 0 e " + ultimoAndar + " (recebido " + andar + ")");
        }
    }
}
