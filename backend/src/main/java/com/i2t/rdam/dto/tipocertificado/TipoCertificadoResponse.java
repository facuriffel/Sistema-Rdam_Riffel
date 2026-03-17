package com.i2t.rdam.dto.tipocertificado;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta con los datos de un tipo de certificado")
public class TipoCertificadoResponse {

    @Schema(description = "ID único del tipo de certificado", example = "1")
    private Long id;

    @Schema(description = "Nombre del tipo de certificado", example = "Antecedentes Penales")
    private String nombre;

    @Schema(description = "Descripción del certificado")
    private String descripcion;

    @Schema(description = "Monto del arancel en pesos", example = "500.00")
    private BigDecimal montoArancel;

    @Schema(description = "Lista de documentos requeridos", example = "[\"DNI frente\", \"DNI dorso\"]")
    private List<String> documentosRequeridos;

    @Schema(description = "Indica si el tipo de certificado está disponible para solicitar", example = "true")
    private boolean activo;
}
