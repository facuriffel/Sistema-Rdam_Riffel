-- ====================================================================
-- V1__init_schema.sql
-- Migración inicial RDAM - Flyway
-- Base de datos: MySQL 8+
-- ====================================================================

-- ======================== USUARIOS ========================
CREATE TABLE usuarios (
    id                      BIGINT          NOT NULL AUTO_INCREMENT,
    email                   VARCHAR(150)    NOT NULL,
    password                VARCHAR(255)    NOT NULL,
    nombre                  VARCHAR(100)    NOT NULL,
    apellido                VARCHAR(100)    NOT NULL,
    cuil                    VARCHAR(11)     NULL,
    rol                     ENUM('CIUDADANO','REVISOR','ADMIN') NOT NULL DEFAULT 'CIUDADANO',
    activo                  BOOLEAN         NOT NULL DEFAULT TRUE,
    debe_cambiar_password   BOOLEAN         NOT NULL DEFAULT FALSE,
    ultimo_login            DATETIME        NULL,
    created_at              DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uk_usuario_email (email),
    UNIQUE KEY uk_usuario_cuil (cuil)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================== TIPOS DE CERTIFICADO ========================
CREATE TABLE tipos_certificado (
    id                      BIGINT          NOT NULL AUTO_INCREMENT,
    nombre                  VARCHAR(200)    NOT NULL,
    descripcion             TEXT            NULL,
    monto_arancel           DECIMAL(10,2)   NOT NULL,
    documentos_requeridos   JSON            NOT NULL,    -- Array de strings: ["DNI frente", "DNI dorso"]
    activo                  BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at              DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uk_tipo_cert_nombre (nombre),
    CONSTRAINT chk_monto_positivo CHECK (monto_arancel > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================== SOLICITUDES ========================
CREATE TABLE solicitudes (
    id                      BIGINT          NOT NULL AUTO_INCREMENT,
    numero_solicitud        VARCHAR(20)     NOT NULL,    -- Ej: RDAM-2026-00001
    ciudadano_id            BIGINT          NOT NULL,
    tipo_certificado_id     BIGINT          NOT NULL,
    revisor_id              BIGINT          NULL,
    estado                  ENUM(
        'PENDIENTE_REVISION',
        'EN_REVISION',
        'APROBADA',
        'RECHAZADA',
        'PENDIENTE_PAGO',
        'PAGADA',
        'CANCELADA',
        'EMITIDA'
    )                                       NOT NULL DEFAULT 'PENDIENTE_REVISION',
    motivo_rechazo          TEXT            NULL,
    id_transaccion          VARCHAR(255)    NULL,        -- ID de la pasarela de pago
    fecha_limite_pago       DATETIME        NULL,        -- NOW() + 7 días al aprobar
    fecha_emision           DATETIME        NULL,
    url_certificado_pdf     VARCHAR(500)    NULL,
    created_at              DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uk_numero_solicitud (numero_solicitud),
    UNIQUE KEY uk_id_transaccion (id_transaccion),
    KEY idx_solicitud_ciudadano (ciudadano_id),
    KEY idx_solicitud_revisor (revisor_id),
    KEY idx_solicitud_estado (estado),

    CONSTRAINT fk_solicitud_ciudadano FOREIGN KEY (ciudadano_id) REFERENCES usuarios(id),
    CONSTRAINT fk_solicitud_tipo FOREIGN KEY (tipo_certificado_id) REFERENCES tipos_certificado(id),
    CONSTRAINT fk_solicitud_revisor FOREIGN KEY (revisor_id) REFERENCES usuarios(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================== DOCUMENTOS ADJUNTOS ========================
CREATE TABLE documentos_adjuntos (
    id                      BIGINT          NOT NULL AUTO_INCREMENT,
    solicitud_id            BIGINT          NOT NULL,
    nombre_original         VARCHAR(255)    NOT NULL,
    nombre_storage          VARCHAR(500)    NOT NULL,    -- Clave en MinIO/S3
    mime_type               VARCHAR(100)    NOT NULL,
    tamanio_bytes           BIGINT          NOT NULL,
    created_at              DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    KEY idx_doc_solicitud (solicitud_id),
    CONSTRAINT fk_doc_solicitud FOREIGN KEY (solicitud_id) REFERENCES solicitudes(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ======================== HISTORIAL DE ESTADOS ========================
CREATE TABLE historial_estados (
    id                      BIGINT          NOT NULL AUTO_INCREMENT,
    solicitud_id            BIGINT          NOT NULL,
    estado_anterior         VARCHAR(30)     NULL,
    estado_nuevo            VARCHAR(30)     NOT NULL,
    usuario_id              BIGINT          NULL,        -- Quién realizó el cambio (NULL = sistema)
    observacion             TEXT            NULL,
    created_at              DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    KEY idx_historial_solicitud (solicitud_id),
    CONSTRAINT fk_hist_solicitud FOREIGN KEY (solicitud_id) REFERENCES solicitudes(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
