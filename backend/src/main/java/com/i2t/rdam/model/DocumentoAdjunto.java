package com.i2t.rdam.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entidad DocumentoAdjunto — archivo subido por el ciudadano como parte de una
 * solicitud.
 * El archivo físico se guarda en el servidor (carpeta uploads/).
 */
@Entity
@Table(name = "documentos_adjuntos", indexes = @Index(name = "idx_doc_solicitud", columnList = "solicitud_id"))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentoAdjunto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private Solicitud solicitud;

    /** Nombre original del archivo tal como lo subió el usuario */
    @Column(name = "nombre_original", nullable = false, length = 255)
    private String nombreOriginal;

    /** Nombre/path en el storage (relativo a carpeta uploads/) */
    @Column(name = "nombre_storage", nullable = false, length = 500)
    private String nombreStorage;

    @Column(name = "mime_type", nullable = false, length = 100)
    private String mimeType;

    @Column(name = "tamanio_bytes", nullable = false)
    private Long tamanioBytes;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
