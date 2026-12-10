// RESPONSÁVEL: Igor — Adapter
package domain.emergencia;

import java.util.Objects;
import java.util.Set;

import externo.fabricantex.ModuloIncendioFabricanteX;

/** Adapter — Adapter. Traduz os registradores do fabricante X para SensorDeEmergencia. */
public class ModuloIncendioAdapter implements SensorDeEmergencia {

    private final ModuloIncendioFabricanteX modulo;

    public ModuloIncendioAdapter(ModuloIncendioFabricanteX modulo) {
        this.modulo = Objects.requireNonNull(modulo, "modulo");
    }

    @Override
    public boolean emAlarme() {
        throw new UnsupportedOperationException("TODO Igor");
    }

    @Override
    public Set<Integer> andaresAfetados() {
        throw new UnsupportedOperationException("TODO Igor");
    }
}
