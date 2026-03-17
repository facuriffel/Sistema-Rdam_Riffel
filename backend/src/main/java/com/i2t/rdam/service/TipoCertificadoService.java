package com.i2t.rdam.service;

import com.i2t.rdam.dto.tipocertificado.TipoCertificadoRequest;
import com.i2t.rdam.dto.tipocertificado.TipoCertificadoResponse;

import java.util.List;

/**
 * Servicio de gestión del catálogo de tipos de certificado.
 */
public interface TipoCertificadoService {

    List<TipoCertificadoResponse> listarActivos();

    TipoCertificadoResponse getById(Long id);

    TipoCertificadoResponse crear(TipoCertificadoRequest request);

    TipoCertificadoResponse actualizar(Long id, TipoCertificadoRequest request);

    void desactivar(Long id);
}
