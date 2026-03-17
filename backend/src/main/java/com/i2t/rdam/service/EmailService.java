package com.i2t.rdam.service;

import com.i2t.rdam.model.Solicitud;
import com.i2t.rdam.model.Usuario;

/**
 * Servicio de envío de emails transaccionales.
 * Implementado en EmailServiceImpl usando Spring Mail + Thymeleaf.
 */
public interface EmailService {

    /** Email de bienvenida al registrarse como ciudadano */
    void enviarBienvenida(Usuario usuario);

    /** Notifica al ciudadano que su solicitud cambió de estado */
    void enviarCambioEstado(String emailCiudadano, String nombreCiudadano, String numeroSolicitud,
            String nombreCertificado, Solicitud.Estado estado, Long solicitudId, String observacion);

    /** Envía el link de recuperación de contraseña */
    void enviarRecuperacionPassword(String email, String nombre, String token);

    /** Envía el código OTP de 6 dígitos para iniciar sesión (Passwordless) */
    void enviarOtpLogin(String email, String nombre, String otp);

    /** Envía el certificado PDF adjunto al correo */
    void enviarCertificadoConAdjunto(String to, String nombre, byte[] pdfContent, String fileName);
}
