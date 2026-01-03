package com.churnsight.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO de respuesta para predicción de churn.
 * 
 * FORMATO REQUERIDO POR EL HACKATHON:
 * {
 *   "prevision": "Va a cancelar",
 *   "probabilidad": 0.81
 * }
 * 
 * @author ChurnInsight Team
 * @version 2.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Respuesta de predicción de churn")
public class ChurnPredictionResponse {
    
    // ============================================================
    // CAMPOS REQUERIDOS POR EL HACKATHON (MVP)
    // ============================================================
    
    @Schema(description = "Predicción de churn", example = "Va a cancelar")
    @JsonProperty("prevision")
    private String prevision;
    
    @Schema(description = "Probabilidad de churn (0.0 a 1.0)", example = "0.81")
    @JsonProperty("probabilidad")
    private Double probabilidad;
    
    // ============================================================
    // CAMPOS ADICIONALES (Valor agregado)
    // ============================================================
    
    @Schema(description = "ID del cliente evaluado", example = "7590-VHVEG")
    private String customerId;
    
    @Schema(description = "Nivel de riesgo", example = "ALTO")
    private String nivelRiesgo;
    
    @Schema(description = "Acciones recomendadas para retención")
    private List<String> recomendaciones;
    
    @Schema(description = "Top 3 factores que influyen en la predicción")
    private List<String> factoresRelevantes;
    
    @Schema(description = "Detalles del análisis de riesgo")
    private Map<String, Object> detallesRiesgo;
    
    // ============================================================
    // METADATOS
    // ============================================================
    
    @Schema(description = "ID de la predicción en base de datos")
    private Long prediccionId;
    
    @Schema(description = "Fecha y hora de la predicción")
    private LocalDateTime fechaPrediccion;
    
    @Schema(description = "Indica si la operación fue exitosa")
    private Boolean success;
    
    @Schema(description = "Mensaje informativo")
    private String mensaje;
}
