package com.i2t.rdam.dto.usuario;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CrearRevisorRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100)
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 100)
    private String apellido;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Email inválido")
    private String email;

    /** Contraseña temporal — el revisor deberá cambiarla al primer login */
    @NotBlank(message = "La contraseña temporal es obligatoria")
    @Size(min = 8)
    private String passwordTemporal;
}
