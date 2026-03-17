package com.i2t.rdam.controller;

import com.i2t.rdam.dto.usuario.CambiarPasswordRequest;
import com.i2t.rdam.dto.usuario.CrearRevisorRequest;
import com.i2t.rdam.dto.usuario.UsuarioResponse;
import com.i2t.rdam.service.UsuarioService;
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
@RequestMapping("/usuarios")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Usuarios", description = "Gestión de usuarios y revisores")
public class UsuarioController {

    private final UsuarioService usuarioService;

    // ======================== PERFIL PROPIO ========================

    @GetMapping("/me")
    @Operation(summary = "Obtener perfil del usuario autenticado")
    public ResponseEntity<UsuarioResponse> getMe() {
        return ResponseEntity.ok(usuarioService.getMe());
    }

    @PatchMapping("/me/cambiar-password")
    @Operation(summary = "Cambiar la contraseña del usuario autenticado")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Contraseña cambiada exitosamente"),
            @ApiResponse(responseCode = "422", description = "Contraseña actual incorrecta o nueva igual a la actual"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    public ResponseEntity<Void> cambiarPassword(@Valid @RequestBody CambiarPasswordRequest request) {
        usuarioService.cambiarPassword(request);
        return ResponseEntity.noContent().build();
    }

    // ======================== ADMIN ========================

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar todos los usuarios (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de usuarios"),
            @ApiResponse(responseCode = "403", description = "Sin permisos de administrador")
    })
    public ResponseEntity<List<UsuarioResponse>> listar() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @GetMapping("/revisores")
    @PreAuthorize("hasAnyRole('ADMIN', 'REVISOR')")
    @Operation(summary = "Listar revisores activos")
    public ResponseEntity<List<UsuarioResponse>> listarRevisores() {
        return ResponseEntity.ok(usuarioService.listarRevisores());
    }

    @PostMapping("/revisor")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear un nuevo revisor (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Revisor creado exitosamente"),
            @ApiResponse(responseCode = "422", description = "Email duplicado"),
            @ApiResponse(responseCode = "403", description = "Sin permisos de administrador")
    })
    public ResponseEntity<UsuarioResponse> crearRevisor(@Valid @RequestBody CrearRevisorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crearRevisor(request));
    }

    @PatchMapping("/{id}/activar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activar usuario (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario activado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<UsuarioResponse> activar(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.activar(id));
    }

    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desactivar usuario — no puede iniciar sesión (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario desactivado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "422", description = "No se puede desactivar un administrador")
    })
    public ResponseEntity<UsuarioResponse> desactivar(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.desactivar(id));
    }
}
