package back.rutas.Events;

import org.springframework.context.ApplicationEvent;

import back.rutas.Models.Tramo;
import lombok.Getter;

@Getter
public class TramoIniciadoEvent extends ApplicationEvent {
    private Tramo tramo;

    public TramoIniciadoEvent(Object source, Tramo tramo) {
        super(source);
        this.tramo = tramo;
    }
}
