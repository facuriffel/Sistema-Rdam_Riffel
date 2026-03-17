package com.i2t.rdam.service;

import com.i2t.rdam.dto.solicitud.SolicitudResponse;
import com.i2t.rdam.dto.solicitud.CrearSolicitudRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Servicio de gestión de solicitudes de certificados.
 * Implementado en SolicitudServiceImpl.
 *
 * Flujo de estados:
 * PENDIENTE → PAGADA → PUBLICADA
 * ↘ RECHAZADA
 * ↘ CANCELADA (cron)
 */
public interface SolicitudService {

    SolicitudResponse crear(CrearSolicitudRequest request);

    Page<SolicitudResponse> getMisSolicitudes(Pageable pageable);

    SolicitudResponse getById(Long id);

    void subirDocumentos(Long solicitudId, List<MultipartFile> archivos);

    /** Genera la URL de pago en PlusPagos para una solicitud PENDIENTE */
    String iniciarPago(Long solicitudId);

    // --- Uso interno (Revisor / Admin) ---

    Page<SolicitudResponse> getDashboard(
            String estado, String cuil, String numero,
            String fechaDesde, String fechaHasta, Pageable pageable);

    Page<SolicitudResponse> getMisAsignadas(Pageable pageable);

    /** PAGADA → PAGADA (Asignar revisor) */
    SolicitudResponse tomarRevision(Long id);


    /** PAGADA → RECHAZADA. @param motivo Min 10 caracteres */
    SolicitudResponse rechazar(Long id, String motivo);


    /** PAGADA → PUBLICADA (genera el certificado PDF) */
    SolicitudResponse emitir(Long id);
}
