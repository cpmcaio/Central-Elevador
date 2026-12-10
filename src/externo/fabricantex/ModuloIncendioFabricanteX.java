// RESPONSÁVEL: Igor — Adapter
package externo.fabricantex;

import java.util.HashMap;
import java.util.Map;

/**
 * Adapter — Adaptee. Simula o módulo da central de incêndio de um fabricante terceiro,
 * com protocolo fixo de registradores (estilo Modbus). Não pode ser alterado pelo projeto.
 * <ul>
 * <li>40001 (status): 0 = normal, 1 = alarme;</li>
 * <li>40002 (zonas): máscara de bits, bit i = andar i afetado.</li>
 * </ul>
 * Os registradores já funcionam na base.
 */
public class ModuloIncendioFabricanteX {

    public static final int REG_STATUS = 40001;
    public static final int REG_ZONAS = 40002;

    private final Map<Integer, Integer> registradores = new HashMap<>();

    public ModuloIncendioFabricanteX() {
        registradores.put(REG_STATUS, 0);
        registradores.put(REG_ZONAS, 0);
    }

    public int lerRegistrador(int endereco) {
        return registradores.get(exigirExistente(endereco));
    }

    public void escreverRegistrador(int endereco, int valor) {
        registradores.put(exigirExistente(endereco), valor);
    }

    private int exigirExistente(int endereco) {
        if (!registradores.containsKey(endereco)) {
            throw new IllegalArgumentException("Registrador inexistente: " + endereco);
        }
        return endereco;
    }
}
