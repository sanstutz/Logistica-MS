package back.rutas.Models;

public enum EstadoRuta {
    ESTIMADA("ESTIMADA"),
    ASIGNADA("ASIGNADA"),
    EN_PROGRESO("EN PROGRESO"),
    FINALIZADA("FINALIZADA");

    private final String displayName;

    EstadoRuta(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
