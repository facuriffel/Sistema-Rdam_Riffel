package com.i2t.rdam.service.impl;

import com.i2t.rdam.dto.usuario.CambiarPasswordRequest;
import com.i2t.rdam.dto.usuario.CrearRevisorRequest;
import com.i2t.rdam.dto.usuario.UsuarioResponse;
import com.i2t.rdam.exception.BusinessException;
import com.i2t.rdam.exception.ResourceNotFoundException;
import com.i2t.rdam.model.Usuario;
import com.i2t.rdam.repository.UsuarioRepository;
import com.i2t.rdam.service.AuthService;
import com.i2t.rdam.service.EmailService;
import com.i2t.rdam.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementación del servicio de gestión de usuarios.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    // ======================== PERFIL PROPIO ========================

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse getMe() {
        return toResponse(authService.getUsuarioActual());
    }

    @Override
    public void cambiarPassword(CambiarPasswordRequest request) {
        Usuario usuario = authService.getUsuarioActual();

        if (!passwordEncoder.matches(request.getPasswordActual(), usuario.getPassword())) {
            throw new BusinessException("PASSWORD_INCORRECTO",
                    "La contraseña actual no es correcta.");
        }
        if (request.getPasswordActual().equals(request.getPasswordNuevo())) {
            throw new BusinessException("PASSWORD_IGUAL",
                    "La nueva contraseña debe ser diferente a la actual.");
        }

        usuario.setPassword(passwordEncoder.encode(request.getPasswordNuevo()));
        usuario.setDebeCambiarPassword(false);
        usuarioRepository.save(usuario);
        log.info("Contraseña actualizada para usuario: {}", usuario.getEmail());
    }

    // ======================== ADMIN ========================

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarRevisores() {
        return usuarioRepository.findAllByRol(Usuario.Rol.REVISOR).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public UsuarioResponse crearRevisor(CrearRevisorRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("EMAIL_DUPLICADO", "Ya existe una cuenta con ese email.");
        }

        Usuario revisor = Usuario.builder()
                .nombre(request.getNombre())
                .apellido(request.getApellido())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPasswordTemporal()))
                .rol(Usuario.Rol.REVISOR)
                .activo(true)
                .debeCambiarPassword(true)
                .build();

        usuarioRepository.save(revisor);
        emailService.enviarBienvenida(revisor); // credenciales temporales
        log.info("Revisor creado: {}", revisor.getEmail());
        return toResponse(revisor);
    }

    @Override
    public UsuarioResponse activar(Long id) {
        Usuario u = findOrThrow(id);
        u.setActivo(true);
        log.info("Usuario activado: {} (id={})", u.getEmail(), id);
        return toResponse(usuarioRepository.save(u));
    }

    @Override
    public UsuarioResponse desactivar(Long id) {
        Usuario u = findOrThrow(id);
        if (u.getRol() == Usuario.Rol.ADMIN) {
            throw new BusinessException("OPERACION_INVALIDA", "No se puede desactivar a un administrador.");
        }
        u.setActivo(false);
        log.info("Usuario desactivado: {} (id={})", u.getEmail(), id);
        return toResponse(usuarioRepository.save(u));
    }

    // ======================== HELPERS ========================

    private Usuario findOrThrow(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + id));
    }

    UsuarioResponse toResponse(Usuario u) {
        return UsuarioResponse.builder()
                .id(u.getId())
                .email(u.getEmail())
                .nombre(u.getNombre())
                .apellido(u.getApellido())
                .cuil(u.getCuil())
                .rol(u.getRol().name())
                .activo(u.isActivo())
                .debeCambiarPassword(u.isDebeCambiarPassword())
                .ultimoLogin(u.getUltimoLogin())
                .createdAt(u.getCreatedAt())
                .build();
    }
}
