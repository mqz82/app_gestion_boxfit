package com.boxfit.api.comun;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;

@RestControllerAdvice
public class ManejadorGlobalExcepciones {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorApi> manejarCredencialesInvalidas(BadCredentialsException ex) {
        ErrorApi error = new ErrorApi("CREDENCIALES_INVALIDAS", ex.getMessage(), null);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorApi> manejarRecursoNoEncontrado(RecursoNoEncontradoException ex) {
        ErrorApi error = new ErrorApi("RECURSO_NO_ENCONTRADO", ex.getMessage(), null);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorApi> manejarValidacion(MethodArgumentNotValidException ex) {
        List<String> errores = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .toList();
        ErrorApi error = new ErrorApi("VALIDACION", "Datos inválidos", errores);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<ErrorApi> manejarAccesoDenegado(AccesoDenegadoException ex) {
        ErrorApi error = new ErrorApi("ACCESO_DENEGADO", ex.getMessage(), null);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorApi> manejarIntegridadDatos(DataIntegrityViolationException ex) {
        ErrorApi error = new ErrorApi("CONFLICTO", "El recurso ya existe o viola una restricción: " + ex.getMostSpecificCause().getMessage(), null);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(EstadoInvalidoException.class)
    public ResponseEntity<ErrorApi> manejarEstadoInvalido(EstadoInvalidoException ex) {
        ErrorApi error = new ErrorApi("ESTADO_INVALIDO", ex.getMessage(), null);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorApi> manejarErrorInterno(Exception ex) {
        ErrorApi error = new ErrorApi("ERROR_INTERNO", ex.getMessage() != null ? ex.getMessage() : "Error interno del servidor", null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    public static class RecursoNoEncontradoException extends RuntimeException {
        public RecursoNoEncontradoException(String mensaje) {
            super(mensaje);
        }
    }

    public static class AccesoDenegadoException extends RuntimeException {
        public AccesoDenegadoException(String mensaje) {
            super(mensaje);
        }
    }

    public static class EstadoInvalidoException extends RuntimeException {
        public EstadoInvalidoException(String mensaje) {
            super(mensaje);
        }
    }
}
