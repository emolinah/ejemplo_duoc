package cl.duoc.rifas.rifa.patterns.strategy;

import cl.duoc.rifas.rifa.domain.entity.Ticket;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * Estrategia: Gana el ticket con el número más bajo (primer comprador).
 * Incentiva comprar temprano.
 */
@Component("sorteoSecuencial")
public class SorteoSecuencialStrategy implements SorteoStrategy {

    @Override
    public List<Ticket> seleccionarGanadores(List<Ticket> tickets, int cantPremios) {
        return tickets.stream()
            .sorted(Comparator.comparing(Ticket::getNumeroTicket))
            .limit(cantPremios)
            .toList();
    }

    @Override
    public String getNombre() {
        return "Sorteo Secuencial (primer comprador)";
    }
}
