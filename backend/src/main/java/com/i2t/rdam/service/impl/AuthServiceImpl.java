package com.i2t.rdam.service.impl;

import com.i2t.rdam.dto.auth.LoginRequest;
import com.i2t.rdam.dto.auth.LoginResponse;
import com.i2t.rdam.dto.auth.RegistroCiudadanoRequest;
import com.i2t.rdam.dto.auth.SolicitudOtpRequest;
import com.i2t.rdam.dto.auth.ValidarOtpRequest;
import com.i2t.rdam.exception.BusinessException;
import com.i2t.rdam.exception.ResourceNotFoundException;
import com.i2t.rdam.model.Usuario;
import com.i2t.rdam.repository.UsuarioRepository;
import com.i2t.rdam.security.JwtService;
import com.i2t.rdam.service.AuthService;
import com.i2t.rdam.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementación del servicio de autenticación.
 * Tokens de recuperación de contraseña se guardan en memoria (Map).
 * En producción usar Redis o una tabla `password_reset_tokens`.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final EmailService emailService;

    /** Token de recuperación → email. Expira en 1 hora (verificado al usar). */
    private final Map<String, ResetTokenEntry> resetTokens = new ConcurrentHashMap<>();

    /** Email → OTP. Expira en 10 minutos. */
    private final Map<String, OtpTokenEntry> otpTokens = new ConcurrentHashMap<>();

    // ======================== LOGIN ========================

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        // Autenticar con Spring Security (lanza excepción si falla)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (!usuario.isActivo()) {
            throw new BusinessException("USUARIO_INACTIVO", "La cuenta está desactivada. Contactá al administrador.");
        }

        // Actualizar último login
        usuario.setUltimoLogin(LocalDateTime.now());
        usuarioRepository.save(usuario);

        UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getEmail());
        String token = jwtService.generateToken(userDetails);

        log.info("Login exitoso: {} ({})", usuario.getEmail(), usuario.getRol());

        return LoginResponse.builder()
                .token(token)
                .tipo("Bearer")
                .email(usuario.getEmail())
                .nombre(usuario.getNombre())
                .apellido(usuario.getApellido())
                .rol(usuario.getRol().name())
                .debeCambiarPassword(usuario.isDebeCambiarPassword())
                .build();
    }

    // ======================== LOGIN OTP (PASSWORDLESS) ========================

    @Override
    public void solicitarOtpLogin(SolicitudOtpRequest request) {
        String email = request.getEmail();
        usuarioRepository.findByEmail(email).ifPresent(usuario -> {
            if (!usuario.isActivo() || usuario.getRol() != Usuario.Rol.CIUDADANO)
                return;

            String otp = String.format("%06d", new SecureRandom().nextInt(999999));
            otpTokens.put(email, new OtpTokenEntry(otp, LocalDateTime.now().plusMinutes(10)));
            emailService.enviarOtpLogin(email, usuario.getNombre(), otp);

            log.info("=================================================");
            log.info("OTP generado para acceso de: {} -> CÓDIGO: {}", email, otp);
            log.info("=================================================");
        });
        // Retornamos silenciosamente aunque el usuario no exista por seguridad
    }

    @Override
    @Transactional
    public LoginResponse validarOtpLogin(ValidarOtpRequest request) {
        String email = request.getEmail();
        String otpInput = request.getOtp();

        OtpTokenEntry entry = otpTokens.get(email);
        if (entry == null || !entry.otp().equals(otpInput)) {
            throw new BusinessException("OTP_INVALIDO", "El código ingresado es incorrecto.");
        }
        if (entry.expira().isBefore(LocalDateTime.now())) {
            otpTokens.remove(email);
            throw new BusinessException("OTP_EXPIRADO", "El código ha expirado. Solicitá uno nuevo.");
        }

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + email));

        if (!usuario.isActivo()) {
            throw new BusinessException("USUARIO_INACTIVO", "La cuenta está desactivada.");
        }

        // Actualizar último login
        usuario.setUltimoLogin(LocalDateTime.now());
        usuarioRepository.save(usuario);

        UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getEmail());
        String token = jwtService.generateToken(userDetails);

        otpTokens.remove(email);
        log.info("Login (OTP) exitoso: {} ({})", usuario.getEmail(), usuario.getRol());

        return LoginResponse.builder()
                .token(token)
                .tipo("Bearer")
                .email(usuario.getEmail())
                .nombre(usuario.getNombre())
                .apellido(usuario.getApellido())
                .rol(usuario.getRol().name())
                .debeCambiarPassword(usuario.isDebeCambiarPassword())
                .build();
    }

    // ======================== REGISTRO ========================

    @Override
    @Transactional
    public void registrarCiudadano(RegistroCiudadanoRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("EMAIL_DUPLICADO", "Ya existe una cuenta con ese email.");
        }
        if (usuarioRepository.existsByCuil(request.getCuil())) {
            throw new BusinessException("CUIL_DUPLICADO", "Ya existe una cuenta con ese CUIL.");
        }

        Usuario usuario = Usuario.builder()
                .nombre(request.getNombre())
                .apellido(request.getApellido())
                .email(request.getEmail())
                .password(passwordEncoder.encode(UUID.randomUUID().toString())) // Autogenerado y oculto
                .cuil(request.getCuil())
                .rol(Usuario.Rol.CIUDADANO)
                .activo(true)
                .debeCambiarPassword(false)
                .build();

        usuarioRepository.save(usuario);
        emailService.enviarBienvenida(usuario);
        log.info("Ciudadano registrado: {}", usuario.getEmail());
    }

    // ======================== RECUPERAR PASSWORD ========================

    @Override
    public void recuperarPassword(String email) {
        // Siempre responder OK para no revelar si el email existe
        usuarioRepository.findByEmail(email).ifPresent(usuario -> {
            String token = UUID.randomUUID().toString();
            resetTokens.put(token, new ResetTokenEntry(email, LocalDateTime.now().plusHours(1)));
            emailService.enviarRecuperacionPassword(email, usuario.getNombre(), token);
            log.info("Token de recuperación generado para: {}", email);
        });
    }

    @Override
    @Transactional
    public void resetearPassword(String token, String nuevaPassword) {
        ResetTokenEntry entry = resetTokens.get(token);

        if (entry == null) {
            throw new BusinessException("TOKEN_INVALIDO", "El enlace de recuperación no es válido.");
        }
        if (entry.expira().isBefore(LocalDateTime.now())) {
            resetTokens.remove(token);
            throw new BusinessException("TOKEN_EXPIRADO", "El enlace de recuperación expiró. Solicitá uno nuevo.");
        }

        Usuario usuario = usuarioRepository.findByEmail(entry.email())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        usuario.setPassword(passwordEncoder.encode(nuevaPassword));
        usuario.setDebeCambiarPassword(false);
        usuarioRepository.save(usuario);

        resetTokens.remove(token);
        log.info("Contraseña reseteada para: {}", entry.email());
    }

    // ======================== USUARIO ACTUAL ========================

    @Override
    public Usuario getUsuarioActual() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario autenticado no encontrado: " + email));
    }

    // ======================== RECORD INTERNO ========================

    private record ResetTokenEntry(String email, LocalDateTime expira) {
    }

    private record OtpTokenEntry(String otp, LocalDateTime expira) {
    }
}
