package com.banco.cliente.exception;

/**
 * Excepción personalizada para cuando no se encuentra un cliente
 */
public class ClienteNotFoundException extends RuntimeException {
    
    public ClienteNotFoundException(String message) {
        super(message);
    }
    
    public ClienteNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}


