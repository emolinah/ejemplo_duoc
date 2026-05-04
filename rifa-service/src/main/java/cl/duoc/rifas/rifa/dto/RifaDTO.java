package cl.duoc.rifas.rifa.dto;

import cl.duoc.rifas.rifa.domain.enums.EstadoRifa;
import cl.duoc.rifas.rifa.domain.enums.TipoRifa;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RifaDTO {

    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100)
    private String nombre;

    @Size(max = 500)
    private String descripcion;

    @NotNull
    @DecimalMin(value = "100", message = "El precio mínimo es $100")
    private BigDecimal precioTicket;

    @NotNull
    @Min(value = 1, message = "Debe haber al menos 1 ticket")
    @Max(value = 10000, message = "Máximo 10.000 tickets")
    private Integer totalTickets;

    private Integer ticketsVendidos;
    private Integer ticketsDisponibles;
    private Double porcentajeVendido;

    private EstadoRifa estado;
    private TipoRifa tipo;
    private LocalDateTime fechaSorteo;
    private String imagenUrl;
    private LocalDateTime createdAt;
    private List<PremioDTO> premios;
}
