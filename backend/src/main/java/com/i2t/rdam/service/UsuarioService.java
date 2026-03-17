package com.i2t.rdam.service;

import com.i2t.rdam.dto.usuario.CambiarPasswordRequest;
import com.i2t.rdam.dto.usuario.CrearRevisorRequest;
import com.i2t.rdam.dto.usuario.UsuarioResponse;

import java.util.List;

/**
 * Servicio de gestión de usuarios y revisores.
 */
public interface UsuarioService {

    UsuarioResponse getMe();

    List<UsuarioResponse> listarTodos();

    List<UsuarioResponse> listarRevisores();

    UsuarioResponse crearRevisor(CrearRevisorRequest request);

    UsuarioResponse activar(Long id);

    UsuarioResponse desactivar(Long id);

    void cambiarPassword(CambiarPasswordRequest request);
}
