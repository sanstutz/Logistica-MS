package back.depositos.msdepositos.Models;

public enum EstadoDeposito {
    ACTIVO("Activo"),
    INACTIVO("Inactivo");
    
    private String displayName;

    EstadoDeposito(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
