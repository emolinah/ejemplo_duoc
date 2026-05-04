package cl.duoc.rifas.rifa.dto;

import cl.duoc.rifas.rifa.domain.enums.TipoRifa;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CrearRifaRequest {

    @NotBlank
    @Size(max = 100)
    private String nombre;

    @Size(max = 500)
    private String descripcion;

    @NotNull
    @DecimalMin("100")
    private BigDecimal precioTicket;

    @NotNull
    @Min(1) @Max(10000)
    private Integer totalTickets;

    private TipoRifa tipo = TipoRifa.SIMPLE;

    private LocalDateTime fechaSorteo;

    private String imagenUrl;

    // Si true, usa el Factory para crear con valores predeterminados
    private boolean usarFactory = false;
}
