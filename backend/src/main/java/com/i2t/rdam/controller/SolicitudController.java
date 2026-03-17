package com.i2t.rdam.controller;

import com.i2t.rdam.dto.solicitud.CrearSolicitudRequest;
import com.i2t.rdam.dto.solicitud.SolicitudResponse;
import com.i2t.rdam.service.SolicitudService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/solicitudes")
@RequiredArgsConstructor
@Tag(name = "Solicitudes", description = "Gestión de solicitudes de certificados")
public class SolicitudController {

    private final SolicitudService solicitudService;

    // ======================== CIUDADANO ========================

    @PostMapping
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Crear nueva solicitud")
    public ResponseEntity<SolicitudResponse> crear(@Valid @RequestBody CrearSolicitudRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(solicitudService.crear(request));
    }

    @GetMapping("/mis-solicitudes")
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Listar mis solicitudes (ciudadano)")
    public ResponseEntity<Page<SolicitudResponse>> misSolicitudes(Pageable pageable) {
        return ResponseEntity.ok(solicitudService.getMisSolicitudes(pageable));
    }

    @PostMapping(value = "/{id}/documentos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Subir documentos adjuntos a una solicitud")
    public ResponseEntity<Void> subirDocumentos(
            @PathVariable Long id,
            @RequestParam("archivos") List<MultipartFile> archivos) {
        solicitudService.subirDocumentos(id, archivos);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/iniciar-pago")
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Iniciar proceso de pago para una solicitud en PENDIENTE")
    public ResponseEntity<String> iniciarPago(@PathVariable Long id) {
        String urlPago = solicitudService.iniciarPago(id);
        return ResponseEntity.ok(urlPago);
    }

    // ======================== COMPARTIDO ========================

    @GetMapping("/{id}")
    @Operation(summary = "Obtener detalle de una solicitud")
    public ResponseEntity<SolicitudResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(solicitudService.getById(id));
    }

    // ======================== INTERNO (REVISOR / ADMIN) ========================

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('REVISOR','ADMIN')")
    @Operation(summary = "Dashboard interno: listar todas las solicitudes con filtros")
    public ResponseEntity<Page<SolicitudResponse>> dashboard(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String cuil,
            @RequestParam(required = false) String numero,
            @RequestParam(required = false) String fechaDesde,
            @RequestParam(required = false) String fechaHasta,
            Pageable pageable) {
        return ResponseEntity.ok(
                solicitudService.getDashboard(estado, cuil, numero, fechaDesde, fechaHasta, pageable));
    }

    @GetMapping("/mis-asignadas")
    @PreAuthorize("hasAnyRole('REVISOR','ADMIN')")
    @Operation(summary = "Solicitudes asignadas al revisor actual")
    public ResponseEntity<Page<SolicitudResponse>> misAsignadas(Pageable pageable) {
        return ResponseEntity.ok(solicitudService.getMisAsignadas(pageable));
    }

    @PatchMapping("/{id}/tomar")
    @PreAuthorize("hasAnyRole('REVISOR','ADMIN')")
    @Operation(summary = "Tomar revisión: Asignarse una solicitud PAGADA")
    public ResponseEntity<SolicitudResponse> tomar(@PathVariable Long id) {
        return ResponseEntity.ok(solicitudService.tomarRevision(id));
    }


    @PostMapping("/{id}/rechazar")
    @PreAuthorize("hasAnyRole('REVISOR','ADMIN')")
    @Operation(summary = "Rechazar solicitud: PAGADA → RECHAZADA")
    public ResponseEntity<SolicitudResponse> rechazar(
            @PathVariable Long id,
            @RequestParam String motivo) {
        return ResponseEntity.ok(solicitudService.rechazar(id, motivo));
    }


    @PostMapping("/{id}/emitir")
    @PreAuthorize("hasAnyRole('REVISOR','ADMIN')")
    @Operation(summary = "Emitir certificado PDF: PAGADA → PUBLICADA")
    public ResponseEntity<SolicitudResponse> emitir(@PathVariable Long id) {
        return ResponseEntity.ok(solicitudService.emitir(id));
    }
}
