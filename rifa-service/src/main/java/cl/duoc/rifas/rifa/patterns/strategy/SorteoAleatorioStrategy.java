package cl.duoc.rifas.rifa.patterns.strategy;

import cl.duoc.rifas.rifa.domain.entity.Ticket;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Estrategia: Sorteo completamente aleatorio.
 * Todos los tickets tienen exactamente la misma probabilidad.
 */
@Component("sorteoAleatorio")
public class SorteoAleatorioStrategy implements SorteoStrategy {

    @Override
    public List<Ticket> seleccionarGanadores(List<Ticket> tickets, int cantPremios) {
        if (tickets.isEmpty() || cantPremios <= 0) {
            return List.of();
        }

        List<Ticket> mezclados = new ArrayList<>(tickets);
        Collections.shuffle(mezclados);

        return mezclados.subList(0, Math.min(cantPremios, mezclados.size()));
    }

    @Override
    public String getNombre() {
        return "Sorteo Aleatorio";
    }
}
