package com.i2t.rdam.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Solicitud de envío de código OTP para login Passwordless")
public class SolicitudOtpRequest {

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene un formato válido")
    @Schema(description = "Email registrado del ciudadano", example = "ciudadano@ejemplo.com")
    private String email;
}
