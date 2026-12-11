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
        for (int andar = 0; andar < Integer.SIZE; andar++) {
            if ((mascara >>> andar & 1) == 1) {
                andares.add(andar);
            }
        }
        return Set.copyOf(andares);
    }
}
