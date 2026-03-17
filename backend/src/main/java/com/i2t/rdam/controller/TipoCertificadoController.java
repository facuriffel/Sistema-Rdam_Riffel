package com.i2t.rdam.controller;

import com.i2t.rdam.dto.tipocertificado.TipoCertificadoRequest;
import com.i2t.rdam.dto.tipocertificado.TipoCertificadoResponse;
import com.i2t.rdam.service.TipoCertificadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tipos-certificado")
@RequiredArgsConstructor
@Tag(name = "Tipos de Certificado", description = "Catálogo de certificados disponibles")
public class TipoCertificadoController {

    private final TipoCertificadoService tipoCertificadoService;

    @GetMapping
    @Operation(summary = "Listar tipos de certificado activos (público)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de tipos activos")
    })
    public ResponseEntity<List<TipoCertificadoResponse>> listar() {
        return ResponseEntity.ok(tipoCertificadoService.listarActivos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener tipo de certificado por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tipo encontrado"),
            @ApiResponse(responseCode = "404", description = "Tipo no encontrado")
    })
    public ResponseEntity<TipoCertificadoResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(tipoCertificadoService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crear nuevo tipo de certificado (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Tipo creado exitosamente"),
            @ApiResponse(responseCode = "422", description = "Nombre duplicado o datos inválidos"),
            @ApiResponse(responseCode = "403", description = "Sin permisos de administrador")
    })
    public ResponseEntity<TipoCertificadoResponse> crear(@Valid @RequestBody TipoCertificadoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tipoCertificadoService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Actualizar tipo de certificado (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tipo actualizado"),
            @ApiResponse(responseCode = "404", description = "Tipo no encontrado"),
            @ApiResponse(responseCode = "422", description = "Nombre duplicado")
    })
    public ResponseEntity<TipoCertificadoResponse> actualizar(
            @PathVariable Long id, @Valid @RequestBody TipoCertificadoRequest request) {
        return ResponseEntity.ok(tipoCertificadoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Desactivar tipo de certificado — soft delete (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Desactivado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Tipo no encontrado")
    })
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        tipoCertificadoService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
