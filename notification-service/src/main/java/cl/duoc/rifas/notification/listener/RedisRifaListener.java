package cl.duoc.rifas.notification.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * ══════════════════════════════════════════════════════
 * PATRÓN OBSERVER via Redis Pub/Sub
 * ══════════════════════════════════════════════════════
 *
 * Flujo completo:
 *  [rifa-service] → publishEvent(SorteoRealizadoEvent)
 *      → RifaEventListener → redis.convertAndSend("rifas:notificaciones", msg)
 *          → RedisRifaListener.onMessage(msg)
 *              → WebSocket broadcast → [Frontend]
 *
 * Los microservicios están DESACOPLADOS: rifa-service no conoce
 * a notification-service. Solo publican en Redis.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class RedisRifaListener {

    private final SimpMessagingTemplate messagingTemplate;

    public void onMessage(String mensaje, String canal) {
        log.info("[REDIS-SUB] Mensaje recibido en '{}': {}", canal, mensaje);

        // Reenviar a todos los clientes WebSocket suscritos
        messagingTemplate.convertAndSend("/topic/rifas", mensaje);
    }
}
