package com.i2t.rdam.service.impl;

import com.i2t.rdam.dto.tipocertificado.TipoCertificadoRequest;
import com.i2t.rdam.dto.tipocertificado.TipoCertificadoResponse;
import com.i2t.rdam.exception.BusinessException;
import com.i2t.rdam.exception.ResourceNotFoundException;
import com.i2t.rdam.model.TipoCertificado;
import com.i2t.rdam.repository.TipoCertificadoRepository;
import com.i2t.rdam.service.TipoCertificadoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementación del servicio de tipos de certificado.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class TipoCertificadoServiceImpl implements TipoCertificadoService {

    private final TipoCertificadoRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<TipoCertificadoResponse> listarActivos() {
        return repository.findAllByActivoTrue().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TipoCertificadoResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    public TipoCertificadoResponse crear(TipoCertificadoRequest request) {
        if (repository.existsByNombre(request.getNombre())) {
            throw new BusinessException("NOMBRE_DUPLICADO",
                    "Ya existe un tipo de certificado con el nombre: " + request.getNombre());
        }
        TipoCertificado tc = TipoCertificado.builder()
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .montoArancel(request.getMontoArancel())
                .documentosRequeridos(request.getDocumentosRequeridos())
                .activo(true)
                .build();
        TipoCertificado saved = repository.save(tc);
        log.info("Tipo de certificado creado: {} (id={})", saved.getNombre(), saved.getId());
        return toResponse(saved);
    }

    @Override
    public TipoCertificadoResponse actualizar(Long id, TipoCertificadoRequest request) {
        TipoCertificado tc = findOrThrow(id);

        // Verificar unicidad del nombre si cambió
        if (!tc.getNombre().equalsIgnoreCase(request.getNombre())
                && repository.existsByNombre(request.getNombre())) {
            throw new BusinessException("NOMBRE_DUPLICADO",
                    "Ya existe un tipo de certificado con el nombre: " + request.getNombre());
        }

        tc.setNombre(request.getNombre());
        tc.setDescripcion(request.getDescripcion());
        tc.setMontoArancel(request.getMontoArancel());
        tc.setDocumentosRequeridos(request.getDocumentosRequeridos());
        log.info("Tipo de certificado actualizado: {} (id={})", tc.getNombre(), id);
        return toResponse(repository.save(tc));
    }

    @Override
    public void desactivar(Long id) {
        TipoCertificado tc = findOrThrow(id);
        tc.setActivo(false);
        repository.save(tc);
        log.info("Tipo de certificado desactivado: {} (id={})", tc.getNombre(), id);
    }

    // ======================== HELPERS ========================

    private TipoCertificado findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de certificado no encontrado: " + id));
    }

    private TipoCertificadoResponse toResponse(TipoCertificado tc) {
        return TipoCertificadoResponse.builder()
                .id(tc.getId())
                .nombre(tc.getNombre())
                .descripcion(tc.getDescripcion())
                .montoArancel(tc.getMontoArancel())
                .documentosRequeridos(tc.getDocumentosRequeridos())
                .activo(tc.isActivo())
                .build();
    }
}
