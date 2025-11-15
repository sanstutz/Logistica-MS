package back.rutas.Events;
import org.springframework.context.ApplicationEvent;

import back.rutas.Models.Tramo;

public class TramoCambioEstadoEvent extends ApplicationEvent {
    private final Tramo tramo;

    public TramoCambioEstadoEvent(Tramo tramo) {
        super(tramo);
        this.tramo = tramo;
    }

    public Tramo getTramo() {
        return tramo;
    }
}
