package back.solicitudes.Models;

public enum EstadoSolicitudEnum {
    BORRADOR("Borrador"),
    PROGRAMADA("Programada"),
    EN_TRANSITO("En Tránsito"),
    ENTREGADA("Entregada");

    private final String displayName;

    EstadoSolicitudEnum(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
