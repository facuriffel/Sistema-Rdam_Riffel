package com.i2t.rdam.controller;

import com.i2t.rdam.dto.auth.LoginRequest;
import com.i2t.rdam.dto.auth.LoginResponse;
import com.i2t.rdam.dto.auth.RegistroCiudadanoRequest;
import com.i2t.rdam.dto.auth.SolicitudOtpRequest;
import com.i2t.rdam.dto.auth.ValidarOtpRequest;
import com.i2t.rdam.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Login, registro y recuperación de contraseña")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión tradicional (Staff)", description = "Retorna un token JWT")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/login/solicitar-otp")
    @Operation(summary = "Solicitar código OTP para login passwordless (Ciudadanos)")
    public ResponseEntity<Void> solicitarOtpLogin(@Valid @RequestBody SolicitudOtpRequest request) {
        authService.solicitarOtpLogin(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/login/validar-otp")
    @Operation(summary = "Validar OTP y obtener token JWT (Ciudadanos)")
    public ResponseEntity<LoginResponse> validarOtpLogin(@Valid @RequestBody ValidarOtpRequest request) {
        return ResponseEntity.ok(authService.validarOtpLogin(request));
    }

    @PostMapping("/registro-ciudadano")
    @Operation(summary = "Registrar ciudadano")
    public ResponseEntity<Void> registrarCiudadano(@Valid @RequestBody RegistroCiudadanoRequest request) {
        authService.registrarCiudadano(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/recuperar-password")
    @Operation(summary = "Solicitar recuperación de contraseña por email")
    public ResponseEntity<Void> recuperarPassword(@RequestParam String email) {
        authService.recuperarPassword(email);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/resetear-password")
    @Operation(summary = "Resetear contraseña con token de recuperación")
    public ResponseEntity<Void> resetearPassword(
            @RequestParam String token,
            @RequestParam String nuevaPassword) {
        authService.resetearPassword(token, nuevaPassword);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    @Operation(summary = "Obtener usuario autenticado actual")
    public ResponseEntity<?> me() {
        return ResponseEntity.ok(authService.getUsuarioActual());
    }
}
