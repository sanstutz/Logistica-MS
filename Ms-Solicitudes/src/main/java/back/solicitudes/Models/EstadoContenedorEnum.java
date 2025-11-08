package back.solicitudes.Models;

public enum EstadoContenedorEnum {
    EN_ORIGEN("En Origen"),
    EN_TRANSITO("En Tránsito"),
    EN_DEPOSITO("En Depósito"),
    ENTREGADO("Entregado");

    private final String displayName;

    EstadoContenedorEnum(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
