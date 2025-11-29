package com.banco.cuenta.exception;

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
 * Manejador global de excepciones para el microservicio de Cuentas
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
     * Maneja excepciones de cuenta no encontrada
     */
    @ExceptionHandler(CuentaNotFoundException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleCuentaNotFound(CuentaNotFoundException ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", HttpStatus.NOT_FOUND.value());
        error.put("error", "Cuenta no encontrada");
        error.put("message", ex.getMessage());
        
        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body(error));
    }

    /**
     * Maneja excepciones de cuenta duplicada
     */
    @ExceptionHandler(CuentaDuplicadaException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleCuentaDuplicada(CuentaDuplicadaException ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", HttpStatus.CONFLICT.value());
        error.put("error", "Cuenta duplicada");
        error.put("message", ex.getMessage());
        
        return Mono.just(ResponseEntity.status(HttpStatus.CONFLICT).body(error));
    }

    /**
     * Maneja excepciones de cliente no encontrado
     */
    @ExceptionHandler(ClienteNoEncontradoException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleClienteNoEncontrado(ClienteNoEncontradoException ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", HttpStatus.BAD_REQUEST.value());
        error.put("error", "Cliente no encontrado");
        error.put("message", ex.getMessage());
        
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error));
    }

    /**
     * Maneja excepciones de saldo insuficiente
     */
    @ExceptionHandler(SaldoInsuficienteException.class)
    public Mono<ResponseEntity<Map<String, Object>>> handleSaldoInsuficiente(SaldoInsuficienteException ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", HttpStatus.BAD_REQUEST.value());
        error.put("error", "Saldo insuficiente");
        error.put("message", ex.getMessage());
        
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error));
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
        
        // Log del error completo para debugging
        ex.printStackTrace();
        
        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error));
    }
}

