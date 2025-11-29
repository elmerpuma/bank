package com.banco.cuenta.exception;

/**
 * Excepción personalizada para cuando no se encuentra una cuenta
 */
public class CuentaNotFoundException extends RuntimeException {
    
    public CuentaNotFoundException(String message) {
        super(message);
    }
    
    public CuentaNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}


