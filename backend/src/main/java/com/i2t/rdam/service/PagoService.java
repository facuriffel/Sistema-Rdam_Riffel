package com.i2t.rdam.service;

import java.util.Map;

/**
 * Servicio de integración con la pasarela de pago.
 * Implementado en PagoServiceImpl.
 */
public interface PagoService {

    /** Genera URL de redirección a la pasarela */
    String generarUrlPago(Long solicitudId);

    /**
     * Valida firma HMAC SHA-256 y procesa el pago.
     * Idempotente: ignora callbacks duplicados.
     */
    void procesarCallbackPasarela(Map<String, Object> payload, String signature);

    /**
     * Cron job: cancela solicitudes en PENDIENTE_PAGO con fecha límite expirada.
     * Ejecuta diariamente a las 02:00 AM.
     */
    void cancelarSolicitudesExpiradas();
}
