// RESPONSÁVEL: Caio — Strategy
package domain.escalonamento;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import domain.excecao.ConfiguracaoInvalidaException;

/**
 * Utilitária: cria estratégias pelo nome (config.csv, cenário) e lista todas
 * (análise de demanda). Não é um padrão. Uma estratégia nova só precisa ser
 * registrada no bloco estático; as estratégias não guardam estado, então as
 * instâncias são compartilhadas.
 */
public final class Estrategias {

    private static final Map<String, EstrategiaEscalonamento> TODAS = new LinkedHashMap<>();

    static {
        registrar(new FcfsEstrategia());
        registrar(new SstfEstrategia());
        registrar(new ScanEstrategia());
    }

    private Estrategias() {
    }

    private static void registrar(EstrategiaEscalonamento e) {
        TODAS.put(e.nome().toUpperCase(Locale.ROOT), e);
    }

    public static EstrategiaEscalonamento porNome(String nome) {
        String chave = nome == null ? "" : nome.trim().toUpperCase(Locale.ROOT);
        EstrategiaEscalonamento e = TODAS.get(chave);
        if (e == null) {
            throw new ConfiguracaoInvalidaException(
                    "Estratégia desconhecida: '" + nome + "' (use " + String.join(", ", TODAS.keySet()) + ")");
        }
        return e;
    }

    /** Estratégias registradas, na ordem de registro, indexadas pelo nome em maiúsculas. */
    public static Map<String, EstrategiaEscalonamento> todas() {
        return Collections.unmodifiableMap(TODAS);
    }
}
