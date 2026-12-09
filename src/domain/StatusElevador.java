package domain;

public enum StatusElevador {
    SUBINDO("Subindo"),
    DESCENDO("Descendo"),
    PARADO("Atual");
    
    private final String status;

    StatusElevador(String status){
        this.status = status;
    }

    public String getStatus(){
        return status;
    }
}
