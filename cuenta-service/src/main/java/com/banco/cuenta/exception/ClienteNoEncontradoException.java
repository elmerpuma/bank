package com.banco.cuenta.exception;

/**
 * Excepción personalizada para cuando no se encuentra un cliente en el microservicio de clientes
 */
public class ClienteNoEncontradoException extends RuntimeException {
    
    public ClienteNoEncontradoException(String message) {
        super(message);
    }
    
    public ClienteNoEncontradoException(String message, Throwable cause) {
        super(message, cause);
    }
}


