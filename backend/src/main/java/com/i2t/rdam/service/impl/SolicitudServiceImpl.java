package com.i2t.rdam.service.impl;

import com.i2t.rdam.dto.solicitud.CrearSolicitudRequest;
import com.i2t.rdam.dto.solicitud.SolicitudResponse;
import com.i2t.rdam.exception.BusinessException;
import com.i2t.rdam.exception.ResourceNotFoundException;
import com.i2t.rdam.model.*;
import com.i2t.rdam.repository.*;
import com.i2t.rdam.service.AuthService;
import com.i2t.rdam.service.EmailService;
import com.i2t.rdam.service.PdfService;
import com.i2t.rdam.service.SolicitudService;
import com.i2t.rdam.service.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de solicitudes.
 *
 * Flujo de estados:
 * PENDIENTE → PAGADA → PUBLICADA
 * ↘ RECHAZADA
 * ↘ CANCELADA (cron)
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class SolicitudServiceImpl implements SolicitudService {

    private final SolicitudRepository solicitudRepository;
    private final TipoCertificadoRepository tipoCertRepository;
    private final DocumentoAdjuntoRepository documentoRepository;
    private final HistorialEstadoRepository historialRepository;
    private final AuthService authService;
    private final StorageService storageService;
    private final PluspagosService pluspagosService;
    private final EmailService emailService;
    private final PdfService pdfService;

    // ======================== CIUDADANO ========================

    @Override
    public SolicitudResponse crear(CrearSolicitudRequest request) {
        Usuario ciudadano = authService.getUsuarioActual();

        TipoCertificado tipo = tipoCertRepository.findById(request.getTipoCertificadoId())
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de certificado no encontrado"));

        if (!tipo.isActivo()) {
            throw new BusinessException("TIPO_INACTIVO",
                    "El tipo de certificado seleccionado no está disponible.");
        }

        Solicitud solicitud = Solicitud.builder()
                .numeroSolicitud(generarNumero())
                .ciudadano(ciudadano)
                .tipoCertificado(tipo)
                .estado(Solicitud.Estado.PENDIENTE)
                .fechaLimitePago(java.time.LocalDateTime.now().plusDays(7))
                .build();

        solicitudRepository.save(solicitud);

        registrarHistorial(solicitud, null, Solicitud.Estado.PENDIENTE, ciudadano,
                "Solicitud creada por el ciudadano");

        log.info("Solicitud creada: {} por {}", solicitud.getNumeroSolicitud(), ciudadano.getEmail());

        // Notificar de forma segura (email es @Async, los datos se pasan por valor)
        notificarCambioEstado(solicitud, null);

        return toResponse(solicitudRepository.findById(solicitud.getId()).orElseThrow());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SolicitudResponse> getMisSolicitudes(Pageable pageable) {
        Usuario ciudadano = authService.getUsuarioActual();
        return solicitudRepository.findByCiudadano(ciudadano, pageable)
                .map(this::toResponse);
    }

    private static final long MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024; // 10 MB
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "application/pdf", "image/jpeg", "image/jpg", "image/png");

    @Override
    public void subirDocumentos(Long solicitudId, List<MultipartFile> archivos) {
        Solicitud solicitud = getSolicitudParaCiudadano(solicitudId);

        if (solicitud.getEstado() != Solicitud.Estado.PENDIENTE
                && solicitud.getEstado() != Solicitud.Estado.PAGADA) {
            throw new BusinessException("ESTADO_INVALIDO",
                    "No se pueden subir documentos en el estado actual: " + solicitud.getEstado());
        }

        for (MultipartFile archivo : archivos) {
            if (archivo.getSize() > MAX_FILE_SIZE_BYTES) {
                throw new BusinessException("ARCHIVO_DEMASIADO_GRANDE",
                        "El archivo '" + archivo.getOriginalFilename() + "' supera el tamaño máximo de 10MB.");
            }
            String mime = archivo.getContentType();
            if (mime == null || !ALLOWED_MIME_TYPES.contains(mime.toLowerCase())) {
                throw new BusinessException("TIPO_ARCHIVO_NO_PERMITIDO",
                        "El archivo '" + archivo.getOriginalFilename()
                                + "' tiene un tipo no permitido. Solo se aceptan PDF, JPG y PNG.");
            }
            String key = storageService.store(archivo, "solicitudes/" + solicitudId);
            DocumentoAdjunto doc = DocumentoAdjunto.builder()
                    .solicitud(solicitud)
                    .nombreOriginal(archivo.getOriginalFilename())
                    .nombreStorage(key)
                    .mimeType(archivo.getContentType())
                    .tamanioBytes(archivo.getSize())
                    .build();
            documentoRepository.save(doc);
        }
        log.info("Subidos {} documentos a solicitud {}", archivos.size(), solicitudId);
    }

    @Override
    public String iniciarPago(Long solicitudId) {
        Solicitud solicitud = getSolicitudParaCiudadano(solicitudId);

        if (solicitud.getEstado() != Solicitud.Estado.PENDIENTE) {
            throw new BusinessException("ESTADO_INVALIDO",
                    "La solicitud no está en estado PENDIENTE. Estado actual: " + solicitud.getEstado());
        }

        String transaccionId = "TXN-" + solicitudId + "-" + System.currentTimeMillis();
        solicitud.setIdTransaccion(transaccionId);
        solicitudRepository.save(solicitud);

        return pluspagosService.generarUrlPago(
                solicitudId,
                transaccionId,
                solicitud.getTipoCertificado().getMontoArancel());
    }

    // ======================== COMPARTIDO ========================

    @Override
    @Transactional(readOnly = true)
    public SolicitudResponse getById(Long id) {
        Usuario actual = authService.getUsuarioActual();
        Solicitud solicitud = getSolicitudById(id);

        if (actual.getRol() == Usuario.Rol.CIUDADANO
                && !solicitud.getCiudadano().getId().equals(actual.getId())) {
            throw new BusinessException("ACCESO_DENEGADO", "No tenés acceso a esta solicitud.");
        }

        return toResponse(solicitud);
    }

    // ======================== INTERNO ========================

    @Override
    @Transactional(readOnly = true)
    public Page<SolicitudResponse> getDashboard(String estado, String cuil, String numero,
            String fechaDesde, String fechaHasta, Pageable pageable) {

        Solicitud.Estado estadoEnum = null;
        if (estado != null && !estado.isBlank()) {
            try {
                estadoEnum = Solicitud.Estado.valueOf(estado.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BusinessException("ESTADO_INVALIDO", "Estado no válido: " + estado);
            }
        }

        LocalDateTime desde = (fechaDesde != null && !fechaDesde.isBlank())
                ? LocalDateTime.parse(fechaDesde + "T00:00:00")
                : null;
        LocalDateTime hasta = (fechaHasta != null && !fechaHasta.isBlank())
                ? LocalDateTime.parse(fechaHasta + "T23:59:59")
                : null;

        return solicitudRepository.findDashboard(
                estadoEnum,
                (cuil != null && !cuil.isBlank()) ? cuil : null,
                (numero != null && !numero.isBlank()) ? numero : null,
                desde, hasta, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SolicitudResponse> getMisAsignadas(Pageable pageable) {
        Usuario revisor = authService.getUsuarioActual();
        return solicitudRepository.findByRevisor(revisor, pageable).map(this::toResponse);
    }

    @Override
    public SolicitudResponse tomarRevision(Long id) {
        Solicitud solicitud = getSolicitudById(id);
        validarEstado(solicitud, Solicitud.Estado.PAGADA, "tomar en revisión");

        Usuario revisor = authService.getUsuarioActual();
        
        solicitud.setRevisor(revisor);
        solicitudRepository.saveAndFlush(solicitud);

        registrarHistorial(solicitud, solicitud.getEstado(), solicitud.getEstado(), revisor,
                "Tomada para revisión por: " + revisor.getNombreCompleto());

        return toResponse(getSolicitudById(id));
    }


    @Override
    public SolicitudResponse rechazar(Long id, String motivo) {
        if (motivo == null || motivo.trim().length() < 10) {
            throw new BusinessException("MOTIVO_INVALIDO",
                    "El motivo de rechazo debe tener al menos 10 caracteres.");
        }

        Solicitud solicitud = getSolicitudById(id);
        validarEstado(solicitud, Solicitud.Estado.PAGADA, "rechazar");

        Usuario revisor = authService.getUsuarioActual();
        Solicitud.Estado anterior = solicitud.getEstado();

        solicitud.setEstado(Solicitud.Estado.RECHAZADA);
        solicitud.setMotivoRechazo(motivo.trim());
        solicitudRepository.save(solicitud);

        registrarHistorial(solicitud, anterior, Solicitud.Estado.RECHAZADA, revisor, motivo.trim());
        notificarCambioEstado(solicitud, "Tu solicitud fue rechazada. Motivo: " + motivo.trim());

        return toResponse(getSolicitudById(id));
    }


    @Override
    public SolicitudResponse emitir(Long id) {
        Solicitud solicitud = getSolicitudById(id);
        validarEstado(solicitud, Solicitud.Estado.PAGADA, "emitir");

        Usuario revisor = authService.getUsuarioActual();
        Solicitud.Estado anterior = solicitud.getEstado();

        // 1. Generar PDF
        byte[] pdfContent = pdfService.generarCertificado(solicitud);
        String fileName = "Certificado_" + solicitud.getNumeroSolicitud() + ".pdf";

        // 2. Subir a MinIO / Almacenamiento
        String storageKey = storageService.store(pdfContent, fileName, "certificados");

        // 3. Actualizar la BD
        solicitud.setEstado(Solicitud.Estado.PUBLICADA);
        solicitud.setFechaEmision(LocalDateTime.now());
        solicitud.setUrlCertificadoPdf(storageKey);
        solicitudRepository.save(solicitud);

        // 4. Registrar en historial
        registrarHistorial(solicitud, anterior, Solicitud.Estado.PUBLICADA, revisor,
                "Certificado emitido y publicado para el ciudadano.");

        // 5. Enviar por Email con adjunto
        emailService.enviarCertificadoConAdjunto(
                solicitud.getCiudadano().getEmail(),
                solicitud.getCiudadano().getNombre(),
                pdfContent,
                fileName);

        return toResponse(getSolicitudById(id));
    }

    // ======================== HELPERS PRIVADOS ========================

    /**
     * Notifica el cambio de estado al ciudadano por email (asíncrono).
     * Los parámetros son Strings, así no hay riesgo de LazyInitializationException.
     */
    private void notificarCambioEstado(Solicitud solicitud, String observacion) {
        // Extraer todos los datos ANTES de salir de la transacción
        String emailCiudadano = solicitud.getCiudadano().getEmail();
        String nombreCiudadano = solicitud.getCiudadano().getNombre();
        String numeroSolicitud = solicitud.getNumeroSolicitud();
        String nombreCertificado = solicitud.getTipoCertificado().getNombre();
        Solicitud.Estado estado = solicitud.getEstado();
        Long solicitudId = solicitud.getId();

        emailService.enviarCambioEstado(
                emailCiudadano, nombreCiudadano, numeroSolicitud,
                nombreCertificado, estado, solicitudId, observacion);
    }

    private String generarNumero() {
        int anio = Year.now().getValue();
        long count = solicitudRepository.countByAnio(anio) + 1;
        return String.format("RDAM-%d-%05d", anio, count);
    }

    private void validarEstado(Solicitud solicitud, Solicitud.Estado esperado, String accion) {
        if (solicitud.getEstado() != esperado) {
            throw new BusinessException("ESTADO_INVALIDO",
                    "No se puede " + accion + " una solicitud en estado " + solicitud.getEstado()
                            + ". Estado requerido: " + esperado);
        }
    }

    private Solicitud getSolicitudById(Long id) {
        return solicitudRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitud no encontrada: " + id));
    }

    private Solicitud getSolicitudParaCiudadano(Long solicitudId) {
        Solicitud solicitud = getSolicitudById(solicitudId);
        Usuario ciudadano = authService.getUsuarioActual();
        if (!solicitud.getCiudadano().getId().equals(ciudadano.getId())) {
            throw new BusinessException("ACCESO_DENEGADO", "Esta solicitud no te pertenece.");
        }
        return solicitud;
    }

    private void registrarHistorial(Solicitud solicitud, Solicitud.Estado anterior,
            Solicitud.Estado nuevo, Usuario usuario, String obs) {
        HistorialEstado h = HistorialEstado.builder()
                .solicitud(solicitud)
                .estadoAnterior(anterior != null ? anterior.name() : null)
                .estadoNuevo(nuevo.name())
                .usuario(usuario)
                .observacion(obs)
                .build();
        historialRepository.save(h);
    }

    // ======================== MAPPING ========================

    private SolicitudResponse toResponse(Solicitud s) {
        List<SolicitudResponse.DocumentoResponse> docsResp = Optional.ofNullable(s.getDocumentos())
                .orElse(Collections.emptyList())
                .stream()
                .map(d -> SolicitudResponse.DocumentoResponse.builder()
                        .id(d.getId())
                        .nombreOriginal(d.getNombreOriginal())
                        .mimeType(d.getMimeType())
                        .tamanioBytes(d.getTamanioBytes())
                        .urlDescarga(storageService.getUrl(d.getNombreStorage()))
                        .build())
                .collect(Collectors.toList());

        List<SolicitudResponse.HistorialEstadoResponse> histResp = Optional.ofNullable(s.getHistorial())
                .orElse(Collections.emptyList())
                .stream()
                .map(h -> SolicitudResponse.HistorialEstadoResponse.builder()
                        .estadoAnterior(h.getEstadoAnterior())
                        .estadoNuevo(h.getEstadoNuevo())
                        .usuarioNombre(h.getUsuario() != null ? h.getUsuario().getNombreCompleto() : "Sistema")
                        .observacion(h.getObservacion())
                        .fecha(h.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        String urlCertificado = null;
        if (s.getEstado() == Solicitud.Estado.PUBLICADA && s.getUrlCertificadoPdf() != null) {
            urlCertificado = storageService.getUrl(s.getUrlCertificadoPdf());
        }

        return SolicitudResponse.builder()
                .id(s.getId())
                .numeroSolicitud(s.getNumeroSolicitud())
                .estado(s.getEstado().name())
                .tipoCertificado(s.getTipoCertificado().getNombre())
                .montoArancel(s.getTipoCertificado().getMontoArancel())
                .ciudadanoNombre(s.getCiudadano().getNombreCompleto())
                .ciudadanoCuil(s.getCiudadano().getCuil())
                .ciudadanoEmail(s.getCiudadano().getEmail())
                .revisorNombre(s.getRevisor() != null ? s.getRevisor().getNombreCompleto() : null)
                .fechaCreacion(s.getCreatedAt())
                .fechaLimitePago(s.getFechaLimitePago())
                .fechaEmision(s.getFechaEmision())
                .documentos(docsResp)
                .historial(histResp)
                .motivoRechazo(s.getMotivoRechazo())
                .urlDescargaCertificado(urlCertificado)
                .build();
    }
}
