package com.i2t.rdam.dto.tipocertificado;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "Datos para crear o actualizar un tipo de certificado")
public class TipoCertificadoRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 200)
    @Schema(description = "Nombre del tipo de certificado", example = "Antecedentes Penales")
    private String nombre;

    @Schema(description = "Descripción del certificado", example = "Certificado oficial de antecedentes penales")
    private String descripcion;

    @NotNull(message = "El monto es obligatorio")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
    @Schema(description = "Monto del arancel en pesos", example = "500.00")
    private BigDecimal montoArancel;

    @NotEmpty(message = "Debe especificar al menos un documento requerido")
    @Schema(description = "Lista de documentos requeridos para tramitar este certificado", example = "[\"DNI frente\", \"DNI dorso\"]")
    private List<String> documentosRequeridos;
}
