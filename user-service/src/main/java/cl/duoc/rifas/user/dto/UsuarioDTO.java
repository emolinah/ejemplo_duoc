package cl.duoc.rifas.user.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioDTO {
    private Long id;
    private String email;
    private String nombre;
    private String rol;
    private Boolean activo;
    private LocalDateTime createdAt;
}
