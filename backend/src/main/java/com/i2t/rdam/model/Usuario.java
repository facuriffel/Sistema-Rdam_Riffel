package com.i2t.rdam.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Entidad Usuario — representa ciudadanos, revisores y administradores del
 * sistema.
 */
@Entity
@Table(name = "usuarios", indexes = {
        @Index(name = "idx_usuario_email", columnList = "email", unique = true),
        @Index(name = "idx_usuario_cuil", columnList = "cuil", unique = true)
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "apellido", nullable = false, length = 100)
    private String apellido;

    /** CUIL de 11 dígitos (solo para ciudadanos) */
    @Column(name = "cuil", length = 11, unique = true)
    private String cuil;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    @Column(nullable = false)
    @Builder.Default
    private boolean activo = true;

    /** Si true, el usuario debe cambiar la contraseña en el próximo login */
    @Column(name = "debe_cambiar_password", nullable = false)
    @Builder.Default
    private boolean debeCambiarPassword = false;

    @Column(name = "ultimo_login")
    private LocalDateTime ultimoLogin;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ======================== ENUM de ROLES ========================
    public enum Rol {
        CIUDADANO,
        REVISOR,
        ADMIN
    }

    // ======================== HELPERS ========================
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }
}
