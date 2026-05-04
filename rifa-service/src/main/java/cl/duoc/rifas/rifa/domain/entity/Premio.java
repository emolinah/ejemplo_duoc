package cl.duoc.rifas.rifa.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "premios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Premio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 300)
    private String descripcion;

    @Column(precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "imagen_url")
    private String imagenUrl;

    @Column(nullable = false)
    @Builder.Default
    private Integer orden = 1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rifa_id", nullable = false)
    private Rifa rifa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_ganador_id")
    private Ticket ticketGanador;
}
