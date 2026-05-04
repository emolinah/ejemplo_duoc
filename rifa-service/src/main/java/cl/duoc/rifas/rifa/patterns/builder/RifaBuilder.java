package cl.duoc.rifas.rifa.patterns.builder;

import cl.duoc.rifas.rifa.domain.entity.Premio;
import cl.duoc.rifas.rifa.domain.entity.Rifa;
import cl.duoc.rifas.rifa.domain.enums.EstadoRifa;
import cl.duoc.rifas.rifa.domain.enums.TipoRifa;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ══════════════════════════════════════════════════════
 * PATRÓN BUILDER (Fluent Builder)
 * ══════════════════════════════════════════════════════
 *
 * Propósito: Construir objetos Rifa complejos paso a paso
 *            con una API fluida y legible.
 *
 * Diferencia con Lombok @Builder:
 *  → Este builder tiene validaciones de negocio y métodos
 *    de conveniencia específicos del dominio.
 *
 * Uso:
 *   Rifa rifa = new RifaBuilder()
 *       .conNombre("Gran Rifa DUOC")
 *       .conPrecioTicket(2000)
 *       .conTotalTickets(50)
 *       .tipoPremium()
 *       .agregarPremio("Auto 0km", 15_000_000)
 *       .sorteoEn(LocalDateTime.now().plusDays(15))
 *       .build();
 */
public class RifaBuilder {

    private String nombre;
    private String descripcion;
    private BigDecimal precioTicket = new BigDecimal("1000");
    private int totalTickets = 100;
    private TipoRifa tipo = TipoRifa.SIMPLE;
    private LocalDateTime fechaSorteo;
    private String imagenUrl;
    private final List<Premio> premios = new ArrayList<>();

    public static RifaBuilder nuevo() {
        return new RifaBuilder();
    }

    public RifaBuilder conNombre(String nombre) {
        this.nombre = nombre;
        return this;
    }

    public RifaBuilder conDescripcion(String descripcion) {
        this.descripcion = descripcion;
        return this;
    }

    public RifaBuilder conPrecioTicket(double precio) {
        this.precioTicket = BigDecimal.valueOf(precio);
        return this;
    }

    public RifaBuilder conTotalTickets(int total) {
        if (total <= 0) throw new IllegalArgumentException("El total de tickets debe ser positivo");
        this.totalTickets = total;
        return this;
    }

    public RifaBuilder tipoSimple() {
        this.tipo = TipoRifa.SIMPLE;
        return this;
    }

    public RifaBuilder tipoPremium() {
        this.tipo = TipoRifa.PREMIUM;
        return this;
    }

    public RifaBuilder tipoExpress() {
        this.tipo = TipoRifa.EXPRESS;
        return this;
    }

    public RifaBuilder sorteoEn(LocalDateTime fecha) {
        this.fechaSorteo = fecha;
        return this;
    }

    public RifaBuilder conImagen(String url) {
        this.imagenUrl = url;
        return this;
    }

    public RifaBuilder agregarPremio(String nombre, double valor) {
        Premio premio = Premio.builder()
            .nombre(nombre)
            .valor(BigDecimal.valueOf(valor))
            .orden(premios.size() + 1)
            .build();
        premios.add(premio);
        return this;
    }

    public Rifa build() {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalStateException("El nombre de la rifa es obligatorio");
        }

        Rifa rifa = Rifa.builder()
            .nombre(nombre)
            .descripcion(descripcion)
            .precioTicket(precioTicket)
            .totalTickets(totalTickets)
            .tipo(tipo)
            .fechaSorteo(fechaSorteo)
            .imagenUrl(imagenUrl)
            .estado(EstadoRifa.BORRADOR)
            .build();

        premios.forEach(p -> {
            p.setRifa(rifa);
            rifa.getPremios().add(p);
        });

        return rifa;
    }
}
