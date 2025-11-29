package com.banco.cliente.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Manejador global de excepciones para el microservicio de Clientes
 * Maneja errores de validación y excepciones personalizadas
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Maneja errores de validación (Bean Validation)
     */
    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleValidationErrors(WebExchangeBindException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put("status", HttpStatus.BAD_REQUEST.value());
        errors.put("error", "Error de validación");
        errors.put("message", ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", ")));
        
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors));
    }

    /**
     * Maneja excepciones de cliente no encontrado
     */
    @ExceptionHandler(ClienteNotFoundException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleClienteNotFound(ClienteNotFoundException ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", HttpStatus.NOT_FOUND.value());
        error.put("error", "Cliente no encontrado");
        error.put("message", ex.getMessage());
        
        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body(error));
    }

    /**
     * Maneja excepciones de cliente duplicado
     */
    @ExceptionHandler(ClienteDuplicadoException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleClienteDuplicado(ClienteDuplicadoException ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", HttpStatus.CONFLICT.value());
        error.put("error", "Cliente duplicado");
        error.put("message", ex.getMessage());
        
        return Mono.just(ResponseEntity.status(HttpStatus.CONFLICT).body(error));
    }

    /**
     * Maneja excepciones generales
     */
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleGenericException(Exception ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        error.put("error", "Error interno del servidor");
        error.put("message", ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName());
        error.put("type", ex.getClass().getSimpleName());
        
        // Agregar causa si existe
        if (ex.getCause() != null) {
            error.put("cause", ex.getCause().getMessage());
            error.put("causeType", ex.getCause().getClass().getSimpleName());
        }
        
        // Log del error completo para debugging
        System.err.println("Error no manejado: " + ex.getClass().getSimpleName());
        System.err.println("Mensaje: " + ex.getMessage());
        ex.printStackTrace();
        
        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error));
    }
}

