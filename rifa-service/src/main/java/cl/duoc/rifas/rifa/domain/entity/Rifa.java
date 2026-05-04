package cl.duoc.rifas.rifa.domain.entity;

import cl.duoc.rifas.rifa.domain.enums.EstadoRifa;
import cl.duoc.rifas.rifa.domain.enums.TipoRifa;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad principal de la Rifa.
 * Patrón Repository: gestionada por RifaRepository.
 */
@Entity
@Table(name = "rifas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"tickets", "premios"})
public class Rifa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(name = "precio_ticket", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioTicket;

    @Column(name = "total_tickets", nullable = false)
    private Integer totalTickets;

    @Column(name = "tickets_vendidos", nullable = false)
    @Builder.Default
    private Integer ticketsVendidos = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private EstadoRifa estado = EstadoRifa.BORRADOR;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TipoRifa tipo = TipoRifa.SIMPLE;

    @Column(name = "fecha_sorteo")
    private LocalDateTime fechaSorteo;

    @Column(name = "imagen_url")
    private String imagenUrl;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "rifa", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Ticket> tickets = new ArrayList<>();

    @OneToMany(mappedBy = "rifa", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Premio> premios = new ArrayList<>();

    public boolean estaCompleta() {
        return ticketsVendidos.equals(totalTickets);
    }

    public int getTicketsDisponibles() {
        return totalTickets - ticketsVendidos;
    }

    public double getPorcentajeVendido() {
        return (ticketsVendidos * 100.0) / totalTickets;
    }
}
