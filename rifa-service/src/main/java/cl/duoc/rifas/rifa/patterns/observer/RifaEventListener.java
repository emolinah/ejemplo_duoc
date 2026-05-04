package cl.duoc.rifas.rifa.patterns.observer;

import cl.duoc.rifas.rifa.domain.entity.Ticket;
import cl.duoc.rifas.rifa.domain.event.RifaCreadaEvent;
import cl.duoc.rifas.rifa.domain.event.SorteoRealizadoEvent;
import cl.duoc.rifas.rifa.domain.event.TicketCompradoEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * ══════════════════════════════════════════════════════
 * PATRÓN OBSERVER (via Spring Events)
 * ══════════════════════════════════════════════════════
 *
 * Propósito: Reaccionar a eventos del dominio sin acoplar
 *            el código que genera el evento con el que lo procesa.
 *
 * Flujo:
 *  RifaService → publica evento con ApplicationEventPublisher
 *  RifaEventListener → escucha y reacciona (log, redis pub/sub, etc.)
 *
 * @Async: los listeners se ejecutan en un hilo separado
 *         para no bloquear la transacción principal.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class RifaEventListener {

    private static final String CANAL_NOTIFICACIONES = "rifas:notificaciones";

    private final RedisTemplate<String, String> redisTemplate;

    @EventListener
    @Async
    public void onRifaCreada(RifaCreadaEvent event) {
        log.info("[OBSERVER] Nueva rifa creada: '{}' (tipo: {})",
            event.getRifa().getNombre(),
            event.getRifa().getTipo());

        String mensaje = String.format(
            "{\"tipo\":\"RIFA_CREADA\",\"rifaId\":%d,\"nombre\":\"%s\"}",
            event.getRifa().getId(),
            event.getRifa().getNombre()
        );
        redisTemplate.convertAndSend(CANAL_NOTIFICACIONES, mensaje);
    }

    @EventListener
    @Async
    public void onTicketComprado(TicketCompradoEvent event) {
        Ticket t = event.getTicket();
        log.info("[OBSERVER] Ticket #{} comprado por usuario {} en rifa {}",
            t.getNumeroTicket(), t.getUsuarioId(), t.getRifa().getId());

        if (event.isRifaCompleta()) {
            log.info("[OBSERVER] ¡La rifa {} está COMPLETA! Iniciando sorteo automático...",
                t.getRifa().getNombre());

            String mensaje = String.format(
                "{\"tipo\":\"RIFA_COMPLETA\",\"rifaId\":%d,\"nombre\":\"%s\"}",
                t.getRifa().getId(), t.getRifa().getNombre()
            );
            redisTemplate.convertAndSend(CANAL_NOTIFICACIONES, mensaje);
        }
    }

    @EventListener
    @Async
    public void onSorteoRealizado(SorteoRealizadoEvent event) {
        log.info("[OBSERVER] Sorteo realizado en rifa '{}'. Ganadores: {}",
            event.getRifaNombre(),
            event.getGanadores().size());

        String ganadores = event.getGanadores().stream()
            .map(t -> "Usuario " + t.getUsuarioId() + " (ticket #" + t.getNumeroTicket() + ")")
            .reduce((a, b) -> a + ", " + b)
            .orElse("ninguno");

        String mensaje = String.format(
            "{\"tipo\":\"SORTEO_REALIZADO\",\"rifaId\":%d,\"nombre\":\"%s\",\"ganadores\":\"%s\"}",
            event.getRifaId(), event.getRifaNombre(), ganadores
        );
        redisTemplate.convertAndSend(CANAL_NOTIFICACIONES, mensaje);
    }
}
