package cl.duoc.rifas.rifa.patterns.strategy;

import cl.duoc.rifas.rifa.domain.entity.Ticket;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Estrategia: Sorteo ponderado por cantidad de tickets.
 * Un usuario con 3 tickets tiene 3x más chances que uno con 1 ticket.
 *
 * Demostración educativa: misma interfaz, algoritmo diferente.
 */
@Component("sorteoPonderado")
public class SorteoPonderadoStrategy implements SorteoStrategy {

    @Override
    public List<Ticket> seleccionarGanadores(List<Ticket> tickets, int cantPremios) {
        if (tickets.isEmpty() || cantPremios <= 0) {
            return List.of();
        }

        // Contamos tickets por usuario (mayor peso = más chances)
        Map<Long, List<Ticket>> ticketsPorUsuario = new HashMap<>();
        for (Ticket t : tickets) {
            ticketsPorUsuario
                .computeIfAbsent(t.getUsuarioId(), k -> new ArrayList<>())
                .add(t);
        }

        // Pool ponderado: un usuario con N tickets aparece N veces
        List<Ticket> poolPonderado = new ArrayList<>(tickets);
        Collections.shuffle(poolPonderado, new Random());

        Set<Long> usuariosGanadores = new LinkedHashSet<>();
        List<Ticket> ganadores = new ArrayList<>();

        for (Ticket t : poolPonderado) {
            if (usuariosGanadores.add(t.getUsuarioId())) {
                ganadores.add(t);
                if (ganadores.size() >= cantPremios) break;
            }
        }

        return ganadores;
    }

    @Override
    public String getNombre() {
        return "Sorteo Ponderado por Tickets";
    }
}
