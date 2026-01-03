package com.churnsight.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 🚨 MANEJADOR GLOBAL DE EXCEPCIONES
 * 
 * Intercepta todas las excepciones de la API y devuelve respuestas
 * estructuradas y amigables para el cliente.
 * 
 * @author ChurnInsight Team
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Maneja errores de validación (@Valid)
     * Cuando los campos del JSON no cumplen las validaciones
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String campo = ((FieldError) error).getField();
            String mensaje = error.getDefaultMessage();
            errores.put(campo, mensaje);
        });
        
        log.warn("Error de validación: {}", errores);
        
        ErrorResponse response = ErrorResponse.builder()
                .success(false)
                .error("ERROR_VALIDACION")
                .mensaje("Los datos enviados no son válidos. Por favor revisa los campos.")
                .detalles(errores)
                .timestamp(LocalDateTime.now())
                .build();
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Maneja excepciones de cliente no encontrado
     */
    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCustomerNotFound(CustomerNotFoundException ex) {
        log.warn("Cliente no encontrado: {}", ex.getMessage());
        
        ErrorResponse response = ErrorResponse.builder()
                .success(false)
                .error("CLIENTE_NO_ENCONTRADO")
                .mensaje(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * Maneja errores de predicción
     */
    @ExceptionHandler(PredictionException.class)
    public ResponseEntity<ErrorResponse> handlePredictionException(PredictionException ex) {
        log.error("Error en predicción: {}", ex.getMessage());
        
        ErrorResponse response = ErrorResponse.builder()
                .success(false)
                .error("ERROR_PREDICCION")
                .mensaje(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * Maneja errores de formato JSON inválido
     */
    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleJsonParseError(
            org.springframework.http.converter.HttpMessageNotReadableException ex) {
        
        log.warn("Error parseando JSON: {}", ex.getMessage());
        
        ErrorResponse response = ErrorResponse.builder()
                .success(false)
                .error("JSON_INVALIDO")
                .mensaje("El formato del JSON enviado no es válido. Verifica la estructura.")
                .timestamp(LocalDateTime.now())
                .build();
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Maneja cualquier otra excepción no controlada
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        log.error("Error no controlado: ", ex);
        
        ErrorResponse response = ErrorResponse.builder()
                .success(false)
                .error("ERROR_INTERNO")
                .mensaje("Ocurrió un error interno. Por favor intenta más tarde.")
                .timestamp(LocalDateTime.now())
                .build();
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    // ================================================================
    // CLASE DE RESPUESTA DE ERROR
    // ================================================================
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Respuesta de error de la API")
    public static class ErrorResponse {
        
        @Schema(description = "Indica si la operación fue exitosa", example = "false")
        private Boolean success;
        
        @Schema(description = "Código del error", example = "ERROR_VALIDACION")
        private String error;
        
        @Schema(description = "Mensaje descriptivo del error")
        private String mensaje;
        
        @Schema(description = "Detalles adicionales del error")
        private Map<String, String> detalles;
        
        @Schema(description = "Fecha y hora del error")
        private LocalDateTime timestamp;
    }
}
