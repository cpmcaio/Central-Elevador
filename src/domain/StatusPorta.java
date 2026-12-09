package domain;

public enum StatusPorta {
    ABERTA("Aberta"),
    FECHADA("Fechada");

    private final String status;

    StatusPorta(String status){
        this.status = status;
    }

    public String getStatus(){
        return this.status;
    }
}
