package com.i2t.rdam.dto.usuario;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos públicos del usuario")
public class UsuarioResponse {

    @Schema(description = "ID único del usuario", example = "1")
    private Long id;

    @Schema(description = "Email del usuario", example = "juan.perez@gmail.com")
    private String email;

    @Schema(description = "Nombre del usuario", example = "Juan")
    private String nombre;

    @Schema(description = "Apellido del usuario", example = "Pérez")
    private String apellido;

    @Schema(description = "CUIL del usuario (solo ciudadanos)", example = "20123456789")
    private String cuil;

    @Schema(description = "Rol del usuario: CIUDADANO, REVISOR o ADMIN", example = "CIUDADANO")
    private String rol;

    @Schema(description = "Si el usuario puede iniciar sesión", example = "true")
    private boolean activo;

    @Schema(description = "Si debe cambiar la contraseña en el próximo login", example = "false")
    private boolean debeCambiarPassword;

    @Schema(description = "Fecha y hora del último login")
    private LocalDateTime ultimoLogin;

    @Schema(description = "Fecha de creación de la cuenta")
    private LocalDateTime createdAt;
}
