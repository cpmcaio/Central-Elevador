package domain.elevador;

/** Situação da porta. Só os estados a alteram, via Elevador (abrirPortaInterna/fecharPortaInterna). */
public enum StatusPorta {
    ABERTA("Aberta"),
    FECHADA("Fechada");

    private final String rotulo;

    StatusPorta(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
