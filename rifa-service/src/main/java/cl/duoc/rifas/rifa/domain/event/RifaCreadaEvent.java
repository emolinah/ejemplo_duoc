package cl.duoc.rifas.rifa.domain.event;

import cl.duoc.rifas.rifa.domain.entity.Rifa;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Patrón Observer (Domain Events).
 * Se publica cuando se crea una rifa nueva.
 */
@Getter
public class RifaCreadaEvent extends ApplicationEvent {

    private final Rifa rifa;

    public RifaCreadaEvent(Object source, Rifa rifa) {
        super(source);
        this.rifa = rifa;
    }
}
