package com.churnsight.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO (Data Transfer Object) para recibir datos del cliente en la petición de predicción.
 * 
 * Este objeto representa todos los datos necesarios para predecir si un cliente
 * va a cancelar (churn) el servicio de telecomunicaciones.
 * 
 * Basado en el dataset: WA_Fn-UseC_-Telco-Customer-Churn.csv
 * 
 * @author ChurnInsight Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Datos del cliente para predicción de churn")
public class ChurnPredictionRequest {
    
    // ============================================================
    // INFORMACIÓN DEMOGRÁFICA DEL CLIENTE
    // ============================================================
    
    @Schema(description = "ID único del cliente", example = "7590-VHVEG")
    @NotBlank(message = "El customerID es obligatorio")
    private String customerID;
    
    @Schema(description = "Género del cliente", example = "Male", allowableValues = {"Male", "Female"})
    @NotBlank(message = "El género es obligatorio")
    @Pattern(regexp = "^(Male|Female)$", message = "Género debe ser 'Male' o 'Female'")
    private String gender;
    
    @Schema(description = "Indica si es adulto mayor (65+)", example = "0", allowableValues = {"0", "1"})
    @NotNull(message = "SeniorCitizen es obligatorio")
    @Min(value = 0, message = "SeniorCitizen debe ser 0 o 1")
    @Max(value = 1, message = "SeniorCitizen debe ser 0 o 1")
    private Integer seniorCitizen;
    
    @Schema(description = "Tiene pareja", example = "Yes", allowableValues = {"Yes", "No"})
    private String partner;
    
    @Schema(description = "Tiene dependientes", example = "No", allowableValues = {"Yes", "No"})
    private String dependents;
    
    // ============================================================
    // INFORMACIÓN DE SERVICIO Y CUENTA
    // ============================================================
    
    @Schema(description = "Meses como cliente (0-72)", example = "12")
    @NotNull(message = "El tenure es obligatorio")
    @Min(value = 0, message = "Tenure no puede ser negativo")
    @Max(value = 100, message = "Tenure no puede ser mayor a 100")
    private Integer tenure;
    
    @Schema(description = "Tiene servicio telefónico", example = "Yes")
    private String phoneService;
    
    @Schema(description = "Tiene múltiples líneas", example = "No")
    private String multipleLines;
    
    @Schema(description = "Tipo de internet", example = "Fiber optic", allowableValues = {"DSL", "Fiber optic", "No"})
    private String internetService;
    
    @Schema(description = "Tiene seguridad online", example = "No")
    private String onlineSecurity;
    
    @Schema(description = "Tiene backup online", example = "No")
    private String onlineBackup;
    
    @Schema(description = "Tiene protección de dispositivo", example = "No")
    private String deviceProtection;
    
    @Schema(description = "Tiene soporte técnico", example = "No")
    private String techSupport;
    
    @Schema(description = "Tiene streaming TV", example = "No")
    private String streamingTV;
    
    @Schema(description = "Tiene streaming películas", example = "No")
    private String streamingMovies;
    
    // ============================================================
    // INFORMACIÓN DE FACTURACIÓN Y PAGO
    // ============================================================
    
    @Schema(description = "Tipo de contrato", example = "Month-to-month", 
            allowableValues = {"Month-to-month", "One year", "Two year"})
    @NotBlank(message = "El tipo de contrato es obligatorio")
    private String contract;
    
    @Schema(description = "Facturación sin papel", example = "Yes")
    private String paperlessBilling;
    
    @Schema(description = "Método de pago", example = "Electronic check")
    private String paymentMethod;
    
    @Schema(description = "Cargo mensual en USD", example = "70.35")
    @NotNull(message = "El cargo mensual es obligatorio")
    @DecimalMin(value = "0.0", message = "El cargo mensual no puede ser negativo")
    private Double monthlyCharges;
    
    @Schema(description = "Total cargos acumulados", example = "140.70")
    private Double totalCharges;
}
