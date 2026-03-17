package com.i2t.rdam.dto.usuario;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Request para que el usuario autenticado cambie su propia contraseña.
 */
@Data
@Schema(description = "Datos necesarios para cambiar la contraseña del usuario autenticado")
public class CambiarPasswordRequest {

    @NotBlank(message = "La contraseña actual es obligatoria")
    @Schema(description = "Contraseña actual del usuario", example = "MiPassword123!")
    private String passwordActual;

    @NotBlank(message = "La nueva contraseña es obligatoria")
    @Size(min = 8, message = "La nueva contraseña debe tener al menos 8 caracteres")
    @Schema(description = "Nueva contraseña (mínimo 8 caracteres)", example = "NuevoPassword456!")
    private String passwordNuevo;
}
