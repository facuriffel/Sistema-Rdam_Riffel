package com.i2t.rdam.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta exitosa de login con el token JWT")
public class LoginResponse {

    @Schema(description = "Token JWT para autenticar las siguientes peticiones")
    private String token;

    @Schema(description = "Tipo de token", example = "Bearer")
    private String tipo;

    @Schema(description = "Email del usuario autenticado", example = "admin@rdam.gob.ar")
    private String email;

    @Schema(description = "Nombre del usuario", example = "Administrador")
    private String nombre;

    @Schema(description = "Apellido del usuario", example = "Sistema")
    private String apellido;

    @Schema(description = "Rol del usuario: CIUDADANO, REVISOR o ADMIN", example = "ADMIN")
    private String rol;

    @Schema(description = "Indica si el usuario debe cambiar su contraseña en el próximo login", example = "true")
    private boolean debeCambiarPassword;
}
