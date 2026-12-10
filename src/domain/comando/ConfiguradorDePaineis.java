// RESPONSÁVEL: Caio — Command
package domain.comando;

import java.util.List;

/**
 * Command — Client. Cria os comandos concretos e os liga aos botões.
 * criarBotoeiras deve devolver a lista indexada pelo andar (índice i = andar i,
 * de 0 a ultimoAndar): o Simulador localiza a botoeira por esse índice.
 */
public class ConfiguradorDePaineis {

    public PainelCabine criarPainelCabine(CentralDeComando c, int ultimoAndar) {
        throw new UnsupportedOperationException("TODO Caio");
    }

    public List<BotoeiraPavimento> criarBotoeiras(CentralDeComando c, int ultimoAndar) {
        throw new UnsupportedOperationException("TODO Caio");
    }
}
