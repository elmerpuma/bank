package com.banco.cuenta.exception;

/**
 * Excepción personalizada para cuando no hay saldo suficiente en una cuenta
 */
public class SaldoInsuficienteException extends RuntimeException {
    
    public SaldoInsuficienteException(String message) {
        super(message);
    }
    
    public SaldoInsuficienteException(String message, Throwable cause) {
        super(message, cause);
    }
}


