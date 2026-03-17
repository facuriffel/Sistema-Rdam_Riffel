package com.i2t.rdam.exception;

import lombok.Getter;

/**
 * Excepción para reglas de negocio → HTTP 422
 * Ejemplos: intentar aprobar una solicitud ya aprobada, monto negativo, etc.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final String code;

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }

    // Constructores de conveniencia para errores frecuentes
    public static BusinessException estadoInvalido(String mensaje) {
        return new BusinessException("ESTADO_INVALIDO", mensaje);
    }

    public static BusinessException accesoNoAutorizado(String mensaje) {
        return new BusinessException("ACCESO_NO_AUTORIZADO", mensaje);
    }

    public static BusinessException recursoExistente(String mensaje) {
        return new BusinessException("RECURSO_EXISTENTE", mensaje);
    }
}
