package com.churnsight.exception;

/**
 * Excepción cuando falla el proceso de predicción
 */
public class PredictionException extends RuntimeException {
    
    public PredictionException(String message) {
        super(message);
    }
    
    public PredictionException(String message, Throwable cause) {
        super(message, cause);
    }
}
