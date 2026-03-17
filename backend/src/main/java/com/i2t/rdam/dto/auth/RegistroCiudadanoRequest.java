package com.i2t.rdam.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@Schema(description = "Datos para registrar un nuevo ciudadano en el sistema")
public class RegistroCiudadanoRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100)
    @Schema(description = "Nombre del ciudadano", example = "Juan")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 100)
    @Schema(description = "Apellido del ciudadano", example = "Pérez")
    private String apellido;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene un formato válido")
    @Schema(description = "Email del ciudadano (usado como nombre de usuario)", example = "juan.perez@gmail.com")
    private String email;

    /**
     * CUIL de 11 dígitos sin guiones.
     * Ejemplo: 20123456789
     */
    @NotBlank(message = "El CUIL es obligatorio")
    @Pattern(regexp = "^\\d{11}$", message = "El CUIL debe tener exactamente 11 dígitos")
    @Schema(description = "CUIL del ciudadano sin guiones (11 dígitos)", example = "20123456789")
    private String cuil;
}
