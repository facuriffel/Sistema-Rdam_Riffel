package com.i2t.rdam.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Solicitud — representa una solicitud de certificado digital.
 * Tiene un ciclo de vida completo con estados definidos en el enum
 * {@link Estado}.
 */
@Entity
@Table(name = "solicitudes", indexes = {
        @Index(name = "uk_numero_solicitud", columnList = "numero_solicitud", unique = true),
        @Index(name = "idx_solicitud_ciudadano", columnList = "ciudadano_id"),
        @Index(name = "idx_solicitud_revisor", columnList = "revisor_id"),
        @Index(name = "idx_solicitud_estado", columnList = "estado")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Solicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Número legible, ej: RDAM-2026-00001 */
    @Column(name = "numero_solicitud", nullable = false, unique = true, length = 20)
    private String numeroSolicitud;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ciudadano_id", nullable = false)
    private Usuario ciudadano;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tipo_certificado_id", nullable = false)
    private TipoCertificado tipoCertificado;

    /** El revisor asignado (null hasta que alguien tome la solicitud) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "revisor_id")
    private Usuario revisor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    @Builder.Default
    private Estado estado = Estado.PENDIENTE;

    @Column(name = "motivo_rechazo", columnDefinition = "TEXT")
    private String motivoRechazo;

    /** ID de la transacción en PlusPagos (para idempotencia del webhook) */
    @Column(name = "id_transaccion", unique = true, length = 255)
    private String idTransaccion;

    /**
     * Fecha límite para pagar (NOW + 7 días al aprobar). Null si no está en
     * PENDIENTE
     */
    @Column(name = "fecha_limite_pago")
    private LocalDateTime fechaLimitePago;

    /** Fecha en que se emitió el certificado */
    @Column(name = "fecha_emision")
    private LocalDateTime fechaEmision;

    /** Path/URL al PDF del certificado generado */
    @Column(name = "url_certificado_pdf", length = 500)
    private String urlCertificadoPdf;

    @OneToMany(mappedBy = "solicitud", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<DocumentoAdjunto> documentos = new ArrayList<>();

    @OneToMany(mappedBy = "solicitud", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("createdAt ASC")
    @Builder.Default
    private List<HistorialEstado> historial = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ======================== ESTADOS ========================

    public enum Estado {
        PENDIENTE,
        PAGADA,
        PUBLICADA,
        RECHAZADA,
        CANCELADA
    }
}
