package back.depositos.msdepositos.Models;

public enum EstadoContenedor {
    EN_DEPOSITO("En Depósito"),
    RETIRADO("Retirado");

    private String displayName;

    EstadoContenedor(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
