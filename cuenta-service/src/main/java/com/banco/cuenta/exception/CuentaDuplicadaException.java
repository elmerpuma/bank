package com.banco.cuenta.exception;

/**
 * Excepción personalizada para cuando se intenta crear una cuenta duplicada
 */
public class CuentaDuplicadaException extends RuntimeException {
    
    public CuentaDuplicadaException(String message) {
        super(message);
    }
    
    public CuentaDuplicadaException(String message, Throwable cause) {
        super(message, cause);
    }
}


