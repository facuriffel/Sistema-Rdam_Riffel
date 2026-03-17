-- ====================================================================
-- V4__update_solicitud_states.sql
-- Actualiza el ENUM de estados de la solicitud al nuevo flujo simplificado.
-- ====================================================================

-- Limpiar tablas para evitar errores de truncado/conversión con datos viejos
DELETE FROM historial_estados;
DELETE FROM documentos_adjuntos;
DELETE FROM solicitudes;

-- Modificar el ENUM de la tabla solicitudes
ALTER TABLE solicitudes MODIFY COLUMN estado ENUM(
    'PENDIENTE',
    'PAGADA',
    'PUBLICADA',
    'RECHAZADA',
    'CANCELADA'
) NOT NULL DEFAULT 'PENDIENTE';
