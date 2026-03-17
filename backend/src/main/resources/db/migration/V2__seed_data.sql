-- ====================================================================
-- V2__seed_data.sql
-- Datos iniciales del sistema RDAM
-- ====================================================================

-- ======================== USUARIO ADMIN POR DEFECTO ========================
-- Password: Admin1234! (BCrypt cost=12 — generado con BCryptPasswordEncoder de Spring)
-- ⚠️  CAMBIAR EN PRODUCCIÓN
INSERT INTO usuarios (email, password, nombre, apellido, rol, activo, debe_cambiar_password)
VALUES (
    'admin@rdam.gob.ar',
    '$2a$12$MuRC3KYEkjcKHY4eQC7Nyu1J7ZVdawgiEhzOl7LC8XjIWfnZnNaPO',
    'Administrador',
    'Sistema',
    'ADMIN',
    TRUE,
    FALSE
);

-- ======================== TIPOS DE CERTIFICADO INICIALES ========================
INSERT INTO tipos_certificado (nombre, descripcion, monto_arancel, documentos_requeridos, activo)
VALUES
(
    'Certificado de Libre Deuda Alimentaria',
    'Registro de Deudores Alimentarios Morosos (RDAM). Certifica el estado actual de deuda del ciudadano.',
    500.00,
    '["DNI frente", "DNI dorso"]',
    TRUE
);
