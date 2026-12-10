package domain.emergencia;

import java.util.Set;

/** Adapter — Target: o que o Elevador entende de um sensor de emergência. */
public interface SensorDeEmergencia {

    boolean emAlarme();

    /** Andares atingidos pelo alarme (térreo = 0). */
    Set<Integer> andaresAfetados();

    /** Sensor que nunca dispara. Usado pelo gêmeo da análise de demanda. */
    static SensorDeEmergencia inativo() {
        return new SensorDeEmergencia() {
            @Override
            public boolean emAlarme() {
                return false;
            }

            @Override
            public Set<Integer> andaresAfetados() {
                return Set.of();
            }
        };
    }
}
