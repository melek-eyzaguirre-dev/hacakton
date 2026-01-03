package com.churnsight.exception;

/**
 * Excepción cuando no se encuentra un cliente
 */
public class CustomerNotFoundException extends RuntimeException {
    
    public CustomerNotFoundException(String message) {
        super(message);
    }
    
    public CustomerNotFoundException(String customerId, Throwable cause) {
        super("Cliente no encontrado con ID: " + customerId, cause);
    }
}
