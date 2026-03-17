package com.i2t.rdam.dto.solicitud;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudResponse {

    private Long id;
    private String numeroSolicitud; // RDAM-2026-00001
    private String estado;
    private String tipoCertificado;
    private BigDecimal montoArancel;

    // Ciudadano
    private String ciudadanoNombre;
    private String ciudadanoCuil;
    private String ciudadanoEmail;

    // Revisor asignado
    private String revisorNombre;

    // Fechas
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaLimitePago;
    private LocalDateTime fechaEmision;

    // Documentos
    private List<DocumentoResponse> documentos;

    // Historial de estados
    private List<HistorialEstadoResponse> historial;

    // Solo si RECHAZADA
    private String motivoRechazo;

    // Solo si EMITIDA — URL firmada temporal (1 hora)
    private String urlDescargaCertificado;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DocumentoResponse {
        private Long id;
        private String nombreOriginal;
        private String mimeType;
        private Long tamanioBytes;
        private String urlDescarga; // URL firmada (válida 1 hora)
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HistorialEstadoResponse {
        private String estadoAnterior;
        private String estadoNuevo;
        private String usuarioNombre; // "Sistema" si automático
        private String observacion;
        private LocalDateTime fecha;
    }
}
