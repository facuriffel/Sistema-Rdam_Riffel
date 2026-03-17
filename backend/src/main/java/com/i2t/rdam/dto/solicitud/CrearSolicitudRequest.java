package com.i2t.rdam.dto.solicitud;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Datos para crear una nueva solicitud de certificado")
public class CrearSolicitudRequest {

    @NotNull(message = "El tipo de certificado es obligatorio")
    @Schema(description = "ID del tipo de certificado a solicitar", example = "1")
    private Long tipoCertificadoId;
}
