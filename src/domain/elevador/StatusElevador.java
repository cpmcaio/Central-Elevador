package domain.elevador;

/** Status de deslocamento exibido no painel (item i). O rótulo é o texto da caixa do PDF. */
public enum StatusElevador {
    SUBINDO("Subindo"),
    DESCENDO("Descendo"),
    PARADO("Atual"),
    EMERGENCIA("Emergência");

    private final String rotulo;

    StatusElevador(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
