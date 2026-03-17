package com.i2t.rdam.service.impl;

import com.i2t.rdam.model.Solicitud;
import com.i2t.rdam.model.Usuario;
import com.i2t.rdam.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

/**
 * Implementación del servicio de email usando Spring Mail + Thymeleaf.
 * Los envíos son @Async para no bloquear los requests HTTP.
 *
 * Si las credenciales de email no están configuradas, los errores se loggean
 * como WARNING (no rompe la app).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.email.from}")
    private String from;

    @Value("${app.email.from-name}")
    private String fromName;

    @Value("${app.url.frontend}")
    private String frontendUrl;

    // ======================== BIENVENIDA ========================
    @Async
    @Override
    public void enviarBienvenida(Usuario usuario) {
        try {
            Context ctx = new Context();
            ctx.setVariable("nombre", usuario.getNombre());
            ctx.setVariable("email", usuario.getEmail());
            ctx.setVariable("loginUrl", frontendUrl + "/login");

            String html = templateEngine.process("email/bienvenida", ctx);
            send(usuario.getEmail(), "Bienvenido a RDAM - Gestión Digital", html);
        } catch (Exception e) {
            log.warn("No se pudo enviar email de bienvenida a {}: {}", usuario.getEmail(), e.getMessage());
        }
    }

    // ======================== CAMBIO DE ESTADO ========================
    @Async
    @Override
    public void enviarCambioEstado(String emailCiudadano, String nombreCiudadano, String numeroSolicitud,
            String nombreCertificado, Solicitud.Estado estado, Long solicitudId, String observacion) {
        try {
            Context ctx = new Context();
            ctx.setVariable("nombre", nombreCiudadano);
            ctx.setVariable("numeroSolicitud", numeroSolicitud);
            ctx.setVariable("estado", estado.name());
            ctx.setVariable("tipoCertificado", nombreCertificado);
            ctx.setVariable("observacion", observacion);
            ctx.setVariable("solicitudUrl", frontendUrl + "/mis-solicitudes/" + solicitudId);

            String asunto = "[RDAM] Solicitud " + numeroSolicitud
                    + " - " + formatEstado(estado);
            String html = templateEngine.process("email/cambio-estado", ctx);
            send(emailCiudadano, asunto, html);
        } catch (Exception e) {
            log.warn("No se pudo enviar email de cambio de estado para solicitud {}: {}",
                    numeroSolicitud, e.getMessage());
        }
    }

    // ======================== RECUPERAR PASSWORD ========================
    @Async
    @Override
    public void enviarRecuperacionPassword(String email, String nombre, String token) {
        try {
            Context ctx = new Context();
            ctx.setVariable("nombre", nombre);
            ctx.setVariable("resetUrl", frontendUrl + "/reset-password?token=" + token);

            String html = templateEngine.process("email/recuperar-password", ctx);
            send(email, "[RDAM] Recuperación de contraseña", html);
        } catch (Exception e) {
            log.warn("No se pudo enviar email de recuperación a {}: {}", email, e.getMessage());
        }
    }

    // ======================== OTP LOGIN ========================
    @Async
    @Override
    public void enviarOtpLogin(String email, String nombre, String otp) {
        try {
            Context ctx = new Context();
            ctx.setVariable("nombre", nombre);
            ctx.setVariable("otp", otp);

            String html = templateEngine.process("email/otp-login", ctx);
            send(email, "[RDAM] Tu código de acceso (" + otp + ")", html);
        } catch (Exception e) {
            log.warn("No se pudo enviar email de OTP a {}: {}", email, e.getMessage());
        }
    }

    // ======================== ENVIO DE CERTIFICADO ========================
    @Async
    @Override
    public void enviarCertificadoConAdjunto(String to, String nombre, byte[] pdfContent, String fileName) {
        try {
            Context ctx = new Context();
            ctx.setVariable("nombre", nombre);
            ctx.setVariable("loginUrl", frontendUrl + "/login");

            String html = templateEngine.process("email/certificado-adjunto", ctx);
            sendWithAttachment(to, "[RDAM] Tu certificado está listo", html, pdfContent, fileName);
        } catch (Exception e) {
            log.warn("No se pudo enviar el certificado adjunto a {}: {}", to, e.getMessage());
        }
    }

    // ======================== INTERNOS ========================

    private void send(String to, String subject, String htmlBody)
            throws MessagingException, java.io.UnsupportedEncodingException {
        sendWithAttachment(to, subject, htmlBody, null, null);
    }

    private void sendWithAttachment(String to, String subject, String htmlBody, byte[] attachment,
            String attachmentName)
            throws MessagingException, java.io.UnsupportedEncodingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(from, fromName);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);

        if (attachment != null && attachmentName != null) {
            helper.addAttachment(attachmentName, new org.springframework.core.io.ByteArrayResource(attachment));
        }

        mailSender.send(message);
        log.debug("Email enviado a {}: {}", to, subject);
    }

    private String formatEstado(Solicitud.Estado estado) {
        return switch (estado) {
            case PENDIENTE -> "Pendiente de pago";
            case PAGADA -> "Pago confirmado - En revisión";
            case PUBLICADA -> "Certificado emitido";
            case RECHAZADA -> "Rechazada";
            case CANCELADA -> "Cancelada";
        };
    }
}
