package pe.com.calixtore.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.persistence.OptimisticLockException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(
        ResourceNotFoundException ex, WebRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(StockInsufficientException.class)
    public ResponseEntity<ApiError> handleStock(
        StockInsufficientException ex, WebRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ApiError> handleBusiness(
        BusinessRuleException ex, WebRequest request) {
        return build(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(
        MethodArgumentNotValidException ex, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return build(HttpStatus.BAD_REQUEST, "Datos de entrada inválidos",
            request, errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraint(
        ConstraintViolationException ex, WebRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleIntegrity(
        DataIntegrityViolationException ex, WebRequest request) {
        return build(HttpStatus.CONFLICT,
            "La operación viola una restricción de datos", request, Map.of());
    }

    @ExceptionHandler({
        OptimisticLockException.class,
        ObjectOptimisticLockingFailureException.class
    })
    public ResponseEntity<ApiError> handleOptimisticLock(
        RuntimeException ex, WebRequest request) {
        return build(HttpStatus.CONFLICT,
            "El registro fue modificado por otra operación. Reintente.",
            request, Map.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(
        AccessDeniedException ex, WebRequest request) {
        return build(HttpStatus.FORBIDDEN, "Acceso denegado", request, Map.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public Object handleNoResource(
        NoResourceFoundException ex, WebRequest request) {
        String mensaje = "La página solicitada no existe";
        if (request.getDescription(false)
            .startsWith("uri=" + request.getContextPath() + "/api/")) {
            return build(HttpStatus.NOT_FOUND, mensaje, request, Map.of());
        }
        return WebExceptionHandler.pagina(HttpStatus.NOT_FOUND, mensaje);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleMethodNotSupported(
        HttpRequestMethodNotSupportedException ex, WebRequest request) {
        return build(HttpStatus.METHOD_NOT_ALLOWED,
            "Método no permitido: " + ex.getMethod(), request, Map.of());
    }

    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ApiError> handleBadRequest(
        Exception ex, WebRequest request) {
        return build(HttpStatus.BAD_REQUEST,
            "La solicitud tiene un formato inválido", request, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(
        Exception ex, WebRequest request) {
        log.error("Error inesperado al procesar la solicitud", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
            "Error interno del servidor", request, Map.of());
    }

    private ResponseEntity<ApiError> build(
        HttpStatus status,
        String message,
        WebRequest request,
        Map<String, String> fieldErrors) {
        ApiError error = new ApiError(
            Instant.now(),
            status.value(),
            status.getReasonPhrase(),
            message,
            request.getDescription(false).replace("uri=", ""),
            fieldErrors);
        return ResponseEntity.status(status).body(error);
    }
}
