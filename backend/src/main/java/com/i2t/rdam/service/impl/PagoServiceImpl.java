package com.i2t.rdam.service.impl;

import com.i2t.rdam.exception.BusinessException;
import com.i2t.rdam.model.HistorialEstado;
import com.i2t.rdam.model.Solicitud;
import com.i2t.rdam.repository.HistorialEstadoRepository;
import com.i2t.rdam.repository.SolicitudRepository;
import com.i2t.rdam.service.EmailService;
import com.i2t.rdam.service.PagoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Implementación del servicio de pagos.
 *
 * El mock PlusPagos envía DOS tipos de payload al mismo endpoint:
 *
 * 1. CALLBACK (callbackSuccess/callbackCancel que configuramos en el POST inicial):
 *    { "transaccionId": "...", "comercioId": "TXN-42-xxx",
 *      "monto": "500.00", "estado": "approved"/"rejected", "fecha": "..." }
 *
 * 2. WEBHOOK (WEBHOOK_URL configurado en el dashboard de PlusPagos):
 *    { "Tipo":"PAGO", "TransaccionPlataformaId":"...",
 *      "TransaccionComercioId":"TXN-42-xxx",
 *      "EstadoId":"3"/"4", "Estado":"REALIZADA"/"RECHAZADA", ... }
 *
 * Este servicio maneja AMBOS formatos.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PagoServiceImpl implements PagoService {

    private final SolicitudRepository       solicitudRepository;
    private final HistorialEstadoRepository historialRepository;
    private final PluspagosService          pluspagosService;
    private final EmailService              emailService;

    @Override
    public String generarUrlPago(Long solicitudId) {
        Solicitud solicitud = solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> new BusinessException("NOT_FOUND", "Solicitud no encontrada: " + solicitudId));
        String transaccionId = "TXN-" + solicitudId + "-" + System.currentTimeMillis();
        solicitud.setIdTransaccion(transaccionId);
        solicitudRepository.save(solicitud);
        return pluspagosService.generarUrlPago(solicitudId, transaccionId,
                solicitud.getTipoCertificado().getMontoArancel());
    }

    @Override
    public void procesarCallbackPasarela(Map<String, Object> payload, String signature) {
        // --- Resolver ID de transacción (ambos formatos) ---
        String transaccionComercioId = getString(payload, "TransaccionComercioId"); // formato webhook
        if (transaccionComercioId == null)
            transaccionComercioId = getString(payload, "comercioId");               // formato callback

        // --- Determinar si el pago fue exitoso (ambos formatos) ---
        boolean pagoExitoso;
        String estadoId = getString(payload, "EstadoId");
        if (estadoId != null) {
            pagoExitoso = "3".equals(estadoId);                                     // webhook: 3 = REALIZADA
        } else {
            pagoExitoso = "approved".equalsIgnoreCase(getString(payload, "estado")); // callback: "approved"
        }

        log.info("Callback pasarela: transaccion={} exitoso={}", transaccionComercioId, pagoExitoso);

        if (transaccionComercioId == null) {
            log.warn("Payload sin ID de transacción: {}", payload);
            return;
        }

        Solicitud solicitud = solicitudRepository.findByIdTransaccion(transaccionComercioId).orElse(null);
        if (solicitud == null) {
            log.warn("No se encontró solicitud con idTransaccion={}", transaccionComercioId);
            return;
        }

        // Idempotencia
        if (solicitud.getEstado() == Solicitud.Estado.PAGADA
                || solicitud.getEstado() == Solicitud.Estado.PUBLICADA) {
            log.info("Callback duplicado ignorado para solicitud {} (ya {})",
                    solicitud.getNumeroSolicitud(), solicitud.getEstado());
            return;
        }

        Solicitud.Estado anterior = solicitud.getEstado();

        if (pagoExitoso) {
            solicitud.setEstado(Solicitud.Estado.PAGADA);
            solicitudRepository.save(solicitud);

            String txPlatId = getString(payload, "TransaccionPlataformaId");
            if (txPlatId == null) txPlatId = getString(payload, "transaccionId");

            registrarHistorial(solicitud, anterior, Solicitud.Estado.PAGADA,
                    "Pago confirmado por PlusPagos. TxId: " + txPlatId);

            // Extraer strings antes de salir de la transacción (evita LazyInit en @Async)
            final String email  = solicitud.getCiudadano().getEmail();
            final String nombre = solicitud.getCiudadano().getNombre();
            final String numero = solicitud.getNumeroSolicitud();
            final String cert   = solicitud.getTipoCertificado().getNombre();
            final Long   sid    = solicitud.getId();

            emailService.enviarCambioEstado(email, nombre, numero, cert,
                    Solicitud.Estado.PAGADA, sid,
                    "Tu pago fue confirmado. Tu solicitud está siendo procesada.");

            log.info("Solicitud {} → PAGADA", solicitud.getNumeroSolicitud());

        } else {
            String estadoDesc = getString(payload, "Estado");
            if (estadoDesc == null) estadoDesc = getString(payload, "estado");
            log.warn("Pago no exitoso para {}. Estado: {}", solicitud.getNumeroSolicitud(), estadoDesc);
            registrarHistorial(solicitud, anterior, solicitud.getEstado(),
                    "Intento de pago fallido. Estado pasarela: " + estadoDesc);
        }
    }

    @Scheduled(cron = "0 0 2 * * *")
    @Override
    public void cancelarSolicitudesExpiradas() {
        List<Solicitud> expiradas = solicitudRepository.findExpiradas(LocalDateTime.now());
        if (expiradas.isEmpty()) { log.debug("Cron - sin solicitudes expiradas"); return; }

        log.info("Cron - cancelando {} solicitudes expiradas", expiradas.size());
        for (Solicitud s : expiradas) {
            Solicitud.Estado anterior = s.getEstado();
            s.setEstado(Solicitud.Estado.CANCELADA);
            solicitudRepository.save(s);
            registrarHistorial(s, anterior, Solicitud.Estado.CANCELADA,
                    "Cancelada automáticamente por falta de pago.");

            final String email  = s.getCiudadano().getEmail();
            final String nombre = s.getCiudadano().getNombre();
            final String numero = s.getNumeroSolicitud();
            final String cert   = s.getTipoCertificado().getNombre();
            final Long   sid    = s.getId();

            emailService.enviarCambioEstado(email, nombre, numero, cert,
                    Solicitud.Estado.CANCELADA, sid,
                    "Tu solicitud fue cancelada por no completar el pago a tiempo.");
        }
    }

    private void registrarHistorial(Solicitud solicitud, Solicitud.Estado anterior,
            Solicitud.Estado nuevo, String obs) {
        historialRepository.save(HistorialEstado.builder()
                .solicitud(solicitud)
                .estadoAnterior(anterior != null ? anterior.name() : null)
                .estadoNuevo(nuevo.name())
                .usuario(null)
                .observacion(obs)
                .build());
    }

    private String getString(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val != null ? val.toString() : null;
    }
}
