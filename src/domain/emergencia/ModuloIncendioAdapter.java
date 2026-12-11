// RESPONSÁVEL: Igor — Adapter
package domain.emergencia;

import java.util.HashSet;
import java.util.Set;

import externo.fabricantex.ModuloIncendioFabricanteX;

/**
 * Adapter — Adapter. Traduz os registradores do fabricante X para SensorDeEmergencia.
 * Não guarda estado: cada chamada lê o registrador na hora. Não conhece o Elevador.
 */
public class ModuloIncendioAdapter implements SensorDeEmergencia {

    private final ModuloIncendioFabricanteX modulo;

    public ModuloIncendioAdapter(ModuloIncendioFabricanteX modulo) {
        if (modulo == null) {
            throw new IllegalArgumentException("O módulo de incêndio não pode ser nulo");
        }
        this.modulo = modulo;
    }

    /** Registrador 40001: 0 = normal, qualquer outro valor = alarme. */
    @Override
    public boolean emAlarme() {
        return modulo.lerRegistrador(ModuloIncendioFabricanteX.REG_STATUS) != 0;
    }

    /** Registrador 40002: máscara de zonas, bit i = andar i. */
    @Override
    public Set<Integer> andaresAfetados() {
        return decodificarZonas(modulo.lerRegistrador(ModuloIncendioFabricanteX.REG_ZONAS));
    }

    private static Set<Integer> decodificarZonas(int mascara) {
        Set<Integer> andares = new HashSet<>();
        // Um int tem 32 bits, então a máscara representa no máximo os andares 0 a 31.
        for (int andar = 0; andar < 32; andar++) {
            int bitDoAndar = 1 << andar;       // andar 6 → 1000000 em binário
            if ((mascara & bitDoAndar) != 0) { // esse bit está ligado na máscara?
                andares.add(andar);
            }
        }
        return Set.copyOf(andares);
    }
}
