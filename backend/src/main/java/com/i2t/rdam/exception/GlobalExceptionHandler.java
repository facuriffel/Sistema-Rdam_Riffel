package com.i2t.rdam.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Captura todas las excepciones y retorna un JSON consistente.
 * Formato: { "error": { "code", "message", "details", "timestamp" } }
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ======================== VALIDACIÓN (400) ========================

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            fieldErrors.put(fieldName, message);
        });
        return buildResponse(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Error de validación", fieldErrors);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParam(MissingServletRequestParameterException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "PARAM_REQUERIDO",
                "Parámetro requerido faltante: " + ex.getParameterName(), null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleJsonMalformado(HttpMessageNotReadableException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "JSON_INVALIDO",
                "El cuerpo de la solicitud no es un JSON válido o tiene formato incorrecto.", null);
    }

    // ======================== RECURSO NO ENCONTRADO (404) ========================

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "NOT_FOUND", ex.getMessage(), null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoHandler(NoResourceFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "ENDPOINT_NO_ENCONTRADO",
                "El endpoint solicitado no existe: " + ex.getResourcePath(), null);
    }

    // ======================== REGLA DE NEGOCIO (422) ========================

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException ex) {
        return buildResponse(HttpStatus.UNPROCESSABLE_ENTITY, ex.getCode(), ex.getMessage(), null);
    }

    // ======================== AUTENTICACIÓN (401) ========================

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthException(AuthenticationException ex) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Credenciales inválidas", null);
    }

    // ======================== AUTORIZACIÓN (403) ========================

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        return buildResponse(HttpStatus.FORBIDDEN, "FORBIDDEN", "No tenés permisos para esta operación", null);
    }

    // ======================== ARCHIVOS DEMASIADO GRANDES (413)
    // ========================

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSize(MaxUploadSizeExceededException ex) {
        return buildResponse(HttpStatus.PAYLOAD_TOO_LARGE, "ARCHIVO_DEMASIADO_GRANDE",
                "El archivo supera el tamaño máximo permitido (10MB).", null);
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<ErrorResponse> handleMultipart(MultipartException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "ERROR_MULTIPART",
                "Error procesando la carga de archivos. Verificá que el Content-Type sea multipart/form-data.", null);
    }

    // ======================== GENÉRICO (500) ========================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        log.error("Error no controlado: ", ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
                ex.getClass().getSimpleName() + ": " + ex.getMessage(), null);
    }

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String code, String message,
            Object details) {
        ErrorResponse response = new ErrorResponse(
                new ErrorResponse.ErrorDetail(code, message, details, LocalDateTime.now()));
        return ResponseEntity.status(status).body(response);
    }

    public record ErrorResponse(ErrorDetail error) {
        public record ErrorDetail(String code, String message, Object details, LocalDateTime timestamp) {
        }
    }
}
