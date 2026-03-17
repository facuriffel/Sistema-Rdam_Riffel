package com.i2t.rdam.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Entidad TipoCertificado — define los tipos de certificados disponibles
 * (Antecedentes Penales, Certificado de Domicilio, Buena Conducta, etc.)
 */
@Entity
@Table(name = "tipos_certificado", indexes = @Index(name = "uk_tipo_cert_nombre", columnList = "nombre", unique = true))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TipoCertificado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 200)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "monto_arancel", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoArancel;

    /**
     * Lista de nombres de documentos requeridos, almacenada como JSON.
     * Ej: ["DNI frente", "DNI dorso", "Foto tipo carnet reciente"]
     */
    @Convert(converter = StringListConverter.class)
    @Column(name = "documentos_requeridos", nullable = false, columnDefinition = "JSON")
    private List<String> documentosRequeridos;

    @Column(nullable = false)
    @Builder.Default
    private boolean activo = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
