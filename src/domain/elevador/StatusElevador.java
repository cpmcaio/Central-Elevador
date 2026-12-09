package domain.elevador;

public enum StatusElevador {
    SUBINDO("Subindo"),
    DESCENDO("Descendo"),
    PARADO("Atual");
    
    private final String rotulo;

    StatusElevador(String rotulo){
        this.rotulo = rotulo;
    }

    public String getRotulo(){
        return rotulo;
    }
}
