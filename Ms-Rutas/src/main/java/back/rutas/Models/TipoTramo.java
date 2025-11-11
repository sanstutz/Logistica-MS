package back.rutas.Models;

public enum TipoTramo {
    ORIGEN_DESTINO("ORIGEN-DESTINO"),
    ORIGEN_DEPOSITO("ORIGEN-DEPOSITO"),
    DEPOSITO_DEPOSITO("DEPOSITO-DESTINO"),
    DEPOSITO_DESTINO("DEPOSITO-DESTINO");
    private final String displayName;
    TipoTramo(String displayName) {
        this.displayName = displayName;
    }
    public String getDisplayName() {
        return displayName;
    }
}

