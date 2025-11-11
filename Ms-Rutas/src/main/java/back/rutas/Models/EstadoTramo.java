package back.rutas.Models;

public enum EstadoTramo {
    PENDIENTE("PENDIENTE"),
    ASIGNADO("ASIGNADO"),
    INICIADO("INICIADO"),
    FINALIZADO("FINALIZADO");

    private final String displayName;

    EstadoTramo(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
