package back.flota.msflota.models;

public enum EstadoCamion {
    DISPONIBLE("Disponible"),
    OCUPADO("Ocupado");
    private final String displayName;
    EstadoCamion(String displayName) {
        this.displayName = displayName;
    }
    public String getDisplayName() {
        return displayName;
    }
}