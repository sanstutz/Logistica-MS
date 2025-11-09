package back.rutas.Events;

import org.springframework.context.ApplicationEvent;

import back.rutas.Models.Tramo;
import lombok.Getter;

@Getter
public class TramoFinalizadoEvent extends ApplicationEvent {
    private Tramo tramo;
    
    public TramoFinalizadoEvent(Object source, Tramo tramo) {
        super(source);
        this.tramo = tramo;
    }
}
