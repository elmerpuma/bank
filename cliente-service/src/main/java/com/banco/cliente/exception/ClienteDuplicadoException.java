package com.banco.cliente.exception;

/**
 * Excepción personalizada para cuando se intenta crear un cliente duplicado
 */
public class ClienteDuplicadoException extends RuntimeException {
    
    public ClienteDuplicadoException(String message) {
        super(message);
    }
    
    public ClienteDuplicadoException(String message, Throwable cause) {
        super(message, cause);
    }
}


