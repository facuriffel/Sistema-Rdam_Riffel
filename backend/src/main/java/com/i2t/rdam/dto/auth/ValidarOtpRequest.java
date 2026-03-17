package com.i2t.rdam.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Validación de código OTP para login")
public class ValidarOtpRequest {

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene un formato válido")
    @Schema(description = "Email registrado del ciudadano", example = "ciudadano@ejemplo.com")
    private String email;

    @NotBlank(message = "El código OTP es obligatorio")
    @Size(min = 6, max = 6, message = "El código debe tener 6 dígitos")
    @Schema(description = "Código de 6 dígitos recibido por email", example = "123456")
    private String otp;
}
