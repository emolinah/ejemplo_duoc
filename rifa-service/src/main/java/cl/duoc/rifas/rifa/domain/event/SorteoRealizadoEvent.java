package cl.duoc.rifas.rifa.domain.event;

import cl.duoc.rifas.rifa.domain.entity.Ticket;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.util.List;

/**
 * Patrón Observer (Domain Events).
 * Se publica cuando se realiza un sorteo.
 */
@Getter
public class SorteoRealizadoEvent extends ApplicationEvent {

    private final Long rifaId;
    private final String rifaNombre;
    private final List<Ticket> ganadores;

    public SorteoRealizadoEvent(Object source, Long rifaId, String rifaNombre, List<Ticket> ganadores) {
        super(source);
        this.rifaId = rifaId;
        this.rifaNombre = rifaNombre;
        this.ganadores = ganadores;
    }
}
