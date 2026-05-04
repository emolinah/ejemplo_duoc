package cl.duoc.rifas.rifa.patterns.factory;

import cl.duoc.rifas.rifa.domain.entity.Premio;
import cl.duoc.rifas.rifa.domain.entity.Rifa;
import cl.duoc.rifas.rifa.domain.enums.EstadoRifa;
import cl.duoc.rifas.rifa.domain.enums.TipoRifa;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ══════════════════════════════════════════════════════
 * PATRÓN FACTORY METHOD
 * ══════════════════════════════════════════════════════
 *
 * Propósito: Centraliza la creación de objetos Rifa con sus
 *            configuraciones predeterminadas según el tipo.
 *
 * Ventaja: Evita lógica de construcción dispersa en el código.
 *          Fácil agregar nuevos tipos sin modificar los clientes.
 */
@Component
public class RifaFactory {

    /**
     * Crea una rifa según su tipo con valores predeterminados razonables.
     */
    public Rifa crearRifa(TipoRifa tipo, String nombre, String descripcion) {
        return switch (tipo) {
            case SIMPLE   -> crearRifaSimple(nombre, descripcion);
            case PREMIUM  -> crearRifaPremium(nombre, descripcion);
            case EXPRESS  -> crearRifaExpress(nombre, descripcion);
        };
    }

    // ── Métodos de fábrica especializados ─────────────────

    private Rifa crearRifaSimple(String nombre, String descripcion) {
        Rifa rifa = Rifa.builder()
            .nombre(nombre)
            .descripcion(descripcion)
            .tipo(TipoRifa.SIMPLE)
            .precioTicket(new BigDecimal("1000"))
            .totalTickets(100)
            .estado(EstadoRifa.BORRADOR)
            .build();

        rifa.getPremios().add(crearPremio(rifa, "1° Premio", "Premio principal", new BigDecimal("50000"), 1));
        return rifa;
    }

    private Rifa crearRifaPremium(String nombre, String descripcion) {
        Rifa rifa = Rifa.builder()
            .nombre(nombre)
            .descripcion(descripcion)
            .tipo(TipoRifa.PREMIUM)
            .precioTicket(new BigDecimal("5000"))
            .totalTickets(50)
            .estado(EstadoRifa.BORRADOR)
            .fechaSorteo(LocalDateTime.now().plusDays(30))
            .build();

        rifa.getPremios().add(crearPremio(rifa, "1° Premio", "Premio principal",  new BigDecimal("150000"), 1));
        rifa.getPremios().add(crearPremio(rifa, "2° Premio", "Premio secundario", new BigDecimal("75000"),  2));
        rifa.getPremios().add(crearPremio(rifa, "3° Premio", "Premio terciario",  new BigDecimal("25000"),  3));
        return rifa;
    }

    private Rifa crearRifaExpress(String nombre, String descripcion) {
        // Express: sorteo automático cuando se venden todos los tickets
        return Rifa.builder()
            .nombre(nombre)
            .descripcion(descripcion)
            .tipo(TipoRifa.EXPRESS)
            .precioTicket(new BigDecimal("2000"))
            .totalTickets(20)
            .estado(EstadoRifa.BORRADOR)
            .build();
    }

    private Premio crearPremio(Rifa rifa, String nombre, String desc, BigDecimal valor, int orden) {
        return Premio.builder()
            .rifa(rifa)
            .nombre(nombre)
            .descripcion(desc)
            .valor(valor)
            .orden(orden)
            .build();
    }
}
