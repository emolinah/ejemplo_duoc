package cl.duoc.rifas.rifa.service.impl;

import cl.duoc.rifas.rifa.domain.entity.Rifa;
import cl.duoc.rifas.rifa.domain.entity.Ticket;
import cl.duoc.rifas.rifa.domain.enums.EstadoRifa;
import cl.duoc.rifas.rifa.domain.enums.TipoRifa;
import cl.duoc.rifas.rifa.domain.event.RifaCreadaEvent;
import cl.duoc.rifas.rifa.domain.event.SorteoRealizadoEvent;
import cl.duoc.rifas.rifa.domain.event.TicketCompradoEvent;
import cl.duoc.rifas.rifa.patterns.strategy.SorteoStrategy;
import cl.duoc.rifas.rifa.repository.RifaRepository;
import cl.duoc.rifas.rifa.repository.TicketRepository;
import cl.duoc.rifas.rifa.service.RifaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Implementación principal del servicio de rifas.
 * Orquesta: Factory, Strategy, Builder, Observer, Repository.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class RifaServiceImpl implements RifaService {

    private final RifaRepository rifaRepository;
    private final TicketRepository ticketRepository;
    private final ApplicationEventPublisher eventPublisher;

    // Patrón Strategy: mapa de estrategias disponibles (inyectadas por Spring)
    private final Map<String, SorteoStrategy> estrategias;

    // ── Crear rifa ─────────────────────────────────────────

    @Override
    @CacheEvict(value = "rifas-activas", allEntries = true)
    public Rifa crearRifa(Rifa rifa) {
        rifa.setEstado(EstadoRifa.BORRADOR);
        Rifa guardada = rifaRepository.save(rifa);

        // Patrón Observer: publicar evento de dominio
        eventPublisher.publishEvent(new RifaCreadaEvent(this, guardada));
        return guardada;
    }

    // ── Consultas ──────────────────────────────────────────

    @Override
    @Cacheable("rifas-activas")
    @Transactional(readOnly = true)
    public List<Rifa> listarRifasActivas() {
        return rifaRepository.findByEstadoOrderByCreatedAtDesc(EstadoRifa.ACTIVA);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Rifa> listarTodasLasRifas() {
        return rifaRepository.findAllOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Rifa obtenerRifaPorId(Long id) {
        return rifaRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Rifa no encontrada: " + id));
    }

    // ── Comprar ticket ─────────────────────────────────────

    @Override
    @CacheEvict(value = "rifas-activas", allEntries = true)
    public Rifa comprarTicket(Long rifaId, Long usuarioId, String usuarioNombre) {
        Rifa rifa = obtenerRifaActiva(rifaId);

        if (rifa.getTicketsDisponibles() == 0) {
            throw new IllegalStateException("No hay tickets disponibles para esta rifa");
        }

        int numeroTicket = rifa.getTicketsVendidos() + 1;
        Ticket ticket = Ticket.builder()
            .rifa(rifa)
            .usuarioId(usuarioId)
            .usuarioNombre(usuarioNombre)
            .numeroTicket(numeroTicket)
            .build();

        rifa.getTickets().add(ticket);
        rifa.setTicketsVendidos(rifa.getTicketsVendidos() + 1);

        // Sorteo automático si la rifa es EXPRESS y se llenó
        if (rifa.getTipo() == TipoRifa.EXPRESS && rifa.estaCompleta()) {
            rifa.setEstado(EstadoRifa.CERRADA);
        }

        Rifa actualizada = rifaRepository.save(rifa);
        Ticket ticketGuardado = actualizada.getTickets()
            .stream()
            .filter(t -> t.getNumeroTicket().equals(numeroTicket))
            .findFirst()
            .orElse(ticket);

        // Patrón Observer: notificar compra
        eventPublisher.publishEvent(
            new TicketCompradoEvent(this, ticketGuardado, actualizada.estaCompleta())
        );

        // Sorteo automático para rifas EXPRESS
        if (rifa.getTipo() == TipoRifa.EXPRESS && actualizada.estaCompleta()) {
            realizarSorteo(rifaId, "sorteoAleatorio");
        }

        return actualizada;
    }

    // ── Realizar sorteo ────────────────────────────────────

    @Override
    @CacheEvict(value = "rifas-activas", allEntries = true)
    public void realizarSorteo(Long rifaId, String nombreEstrategia) {
        Rifa rifa = obtenerRifaPorId(rifaId);

        if (rifa.getEstado() == EstadoRifa.SORTEADA) {
            throw new IllegalStateException("Esta rifa ya fue sorteada");
        }

        // Patrón Strategy: seleccionar estrategia de sorteo
        SorteoStrategy estrategia = estrategias.getOrDefault(
            nombreEstrategia,
            estrategias.get("sorteoAleatorio")
        );
        log.info("Realizando sorteo con estrategia: {}", estrategia.getNombre());

        List<Ticket> tickets = ticketRepository.findByRifaId(rifaId);
        int cantPremios = rifa.getPremios().size();
        List<Ticket> ganadores = estrategia.seleccionarGanadores(tickets, cantPremios);

        // Marcar ganadores
        ganadores.forEach(t -> t.setEsGanador(true));
        ticketRepository.saveAll(ganadores);

        // Asociar premios a ganadores
        for (int i = 0; i < Math.min(ganadores.size(), rifa.getPremios().size()); i++) {
            rifa.getPremios().get(i).setTicketGanador(ganadores.get(i));
        }

        rifa.setEstado(EstadoRifa.SORTEADA);
        rifaRepository.save(rifa);

        // Patrón Observer: publicar evento de sorteo
        eventPublisher.publishEvent(
            new SorteoRealizadoEvent(this, rifaId, rifa.getNombre(), ganadores)
        );
    }

    // ── Helper privado ─────────────────────────────────────

    private Rifa obtenerRifaActiva(Long rifaId) {
        Rifa rifa = obtenerRifaPorId(rifaId);
        if (rifa.getEstado() != EstadoRifa.ACTIVA) {
            throw new IllegalStateException("La rifa no está activa (estado: " + rifa.getEstado() + ")");
        }
        return rifa;
    }
}
