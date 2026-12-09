package domain.elevador;

public enum StatusPorta {
    ABERTA("Aberta"),
    FECHADA("Fechada");

    private final String rotulo;

    StatusPorta(String rotulo){
        this.rotulo = rotulo;
    }

    public String getRotulo(){
        return this.rotulo;
    }
}
