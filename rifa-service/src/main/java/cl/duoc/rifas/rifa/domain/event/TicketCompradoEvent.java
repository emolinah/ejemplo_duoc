package cl.duoc.rifas.rifa.domain.event;

import cl.duoc.rifas.rifa.domain.entity.Ticket;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Patrón Observer (Domain Events).
 * Se publica cuando un usuario compra un ticket.
 */
@Getter
public class TicketCompradoEvent extends ApplicationEvent {

    private final Ticket ticket;
    private final boolean rifaCompleta;

    public TicketCompradoEvent(Object source, Ticket ticket, boolean rifaCompleta) {
        super(source);
        this.ticket = ticket;
        this.rifaCompleta = rifaCompleta;
    }
}
