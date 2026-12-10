// RESPONSÁVEL: Caio — Strategy
package domain.escalonamento;

import java.util.List;
import java.util.Locale;

import domain.excecao.ConfiguracaoInvalidaException;

/**
 * Utilitária: cria estratégias pelo nome (config.csv, cenário) e lista todas
 * (análise de demanda). Não é um padrão. porNome() e todas() já funcionam na base.
 */
public final class Estrategias {

    private Estrategias() {
    }

    /** @throws ConfiguracaoInvalidaException se o nome não for FCFS, SSTF ou SCAN */
    public static EstrategiaEscalonamento porNome(String nome) {
        String chave = nome == null ? "" : nome.trim().toUpperCase(Locale.ROOT);
        return switch (chave) {
            case "FCFS" -> new FcfsEstrategia();
            case "SSTF" -> new SstfEstrategia();
            case "SCAN" -> new ScanEstrategia();
            default -> throw new ConfiguracaoInvalidaException(
                    "Estratégia desconhecida: '" + nome + "' (use FCFS, SSTF ou SCAN)");
        };
    }

    public static List<EstrategiaEscalonamento> todas() {
        return List.of(new FcfsEstrategia(), new SstfEstrategia(), new ScanEstrategia());
    }
}
