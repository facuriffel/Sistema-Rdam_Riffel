package com.i2t.rdam.service;

import com.i2t.rdam.dto.auth.LoginRequest;
import com.i2t.rdam.dto.auth.LoginResponse;
import com.i2t.rdam.dto.auth.RegistroCiudadanoRequest;
import com.i2t.rdam.dto.auth.SolicitudOtpRequest;
import com.i2t.rdam.dto.auth.ValidarOtpRequest;
import com.i2t.rdam.model.Usuario;

/**
 * Servicio de autenticación y gestión de sesiones.
 * Implementado en AuthServiceImpl.
 */
public interface AuthService {

    /** Inicia sesión con contraseña (Personal Interno) */
    LoginResponse login(LoginRequest request);

    /** Inicia flujo Passwordless generando código OTP (Ciudadanos) */
    void solicitarOtpLogin(SolicitudOtpRequest request);

    /** Finaliza flujo Passwordless y retorna JWT (Ciudadanos) */
    LoginResponse validarOtpLogin(ValidarOtpRequest request);

    /** Registra un nuevo ciudadano (sin contraseña) */
    void registrarCiudadano(RegistroCiudadanoRequest request);

    /** Envía email con link de recuperación de contraseña */
    void recuperarPassword(String email);

    /** Cambia la contraseña usando el token de recuperación */
    void resetearPassword(String token, String nuevaPassword);

    /** Retorna el usuario actualmente autenticado (vía SecurityContext) */
    Usuario getUsuarioActual();
}
