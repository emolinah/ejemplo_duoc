package cl.duoc.rifas.rifa.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PremioDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal valor;
    private String imagenUrl;
    private Integer orden;
    private Long ticketGanadorId;
    private String ganadorNombre;
}
