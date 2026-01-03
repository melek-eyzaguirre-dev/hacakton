package com.churnsight.controller;

import com.churnsight.dto.ChurnPredictionRequest;
import com.churnsight.dto.ChurnPredictionResponse;
import com.churnsight.model.ChurnPrediction;
import com.churnsight.service.ChurnPredictionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 🎯 CONTROLLER DE PREDICCIÓN DE CHURN
 * 
 * Endpoints para predecir riesgo de cancelación de clientes.
 * 
 * OBJETIVOS DEL HACKATHON:
 * 1. POST /predict → Identificar clientes con riesgo de churn
 * 2. GET /predict/prioritized → Priorizar acciones de retención
 * 3. GET /predict/dashboard → Medir impacto a lo largo del tiempo
 * 
 * @author ChurnInsight Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "🎯 Predicción de Churn", description = "Endpoints para predecir riesgo de cancelación de clientes")
public class PredictController {

    private final ChurnPredictionService predictionService;

    /**
     * ✅ Estado de la API
     * GET http://localhost:8080/api/v1/status
     */
    @Operation(summary = "Estado de la API", description = "Verifica que la API esté funcionando")
    @GetMapping(value = "/status", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> getStatus() {
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "ChurnInsight API funcionando correctamente",
                "version", "1.0",
                "endpoints", List.of(
                    "POST /api/v1/predict - Predecir churn de un cliente",
                    "GET /api/v1/predict/prioritized - Clientes priorizados por riesgo",
                    "GET /api/v1/predict/dashboard - Métricas del dashboard",
                    "GET /api/v1/predict/history - Historial de predicciones"
                )
        ));
    }

    /**
     * 🔮 PREDECIR CHURN DE UN CLIENTE
     * 
     * POST http://localhost:8080/api/v1/predict
     * Content-Type: application/json
     * 
     * Body: JSON con datos del cliente
     * 
     * Respuesta: Probabilidad de churn, nivel de riesgo y recomendaciones
     */
    @Operation(
        summary = "Predecir Churn de un Cliente",
        description = """
            Calcula la probabilidad de que un cliente cancele su servicio.
            
            **Formato de respuesta del hackathon:**
            ```json
            {
              "prevision": "Va a cancelar",
              "probabilidad": 0.81
            }
            ```
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200", 
            description = "Predicción exitosa",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ChurnPredictionResponse.class),
                examples = @ExampleObject(
                    name = "Cliente alto riesgo",
                    value = """
                        {
                          "prevision": "Va a cancelar",
                          "probabilidad": 0.81,
                          "customerId": "HIGH-RISK-001",
                          "nivelRiesgo": "CRÍTICO"
                        }
                        """
                )
            )
        ),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos")
    })
    @PostMapping(value = "/predict", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ChurnPredictionResponse> predictChurn(
            @Valid @RequestBody ChurnPredictionRequest request) {
        
        log.info("Recibida solicitud de predicción para cliente: {}", request.getCustomerID());
        
        ChurnPredictionResponse response = predictionService.predictChurn(request);
        
        return ResponseEntity.ok(response);
    }

    /**
     * 📊 CLIENTES PRIORIZADOS POR RIESGO DE CHURN
     * 
     * GET http://localhost:8080/api/v1/predict/prioritized
     * 
     * Retorna los clientes ordenados de mayor a menor riesgo,
     * con recomendaciones de retención para cada uno.
     * 
     * Útil para que el equipo de retención sepa a quién contactar primero.
     */
    @Operation(
        summary = "Clientes Priorizados por Riesgo",
        description = "Retorna clientes ordenados de mayor a menor riesgo de churn"
    )
    @GetMapping(value = "/predict/prioritized", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> getCustomersPrioritized() {
        log.info("Consultando clientes priorizados por riesgo");
        
        List<Map<String, Object>> prioritized = predictionService.getCustomersPrioritizedByRisk();
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Clientes ordenados por riesgo de churn (mayor a menor)",
            "totalCustomers", prioritized.size(),
            "customers", prioritized
        ));
    }

    /**
     * 📈 DASHBOARD DE MÉTRICAS
     * 
     * GET http://localhost:8080/api/v1/predict/dashboard
     * 
     * Retorna métricas generales para el dashboard:
     * - Total de clientes
     * - Tasa de churn
     * - Distribución por nivel de riesgo
     * - Total de predicciones realizadas
     */
    @Operation(
        summary = "Dashboard de Métricas",
        description = "Retorna métricas generales: tasa de churn, distribución por riesgo, etc."
    )
    @GetMapping(value = "/predict/dashboard", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> getDashboard() {
        log.info("Consultando métricas del dashboard");
        
        Map<String, Object> metrics = predictionService.getDashboardMetrics();
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "metrics", metrics
        ));
    }

    /**
     * 📜 HISTORIAL DE PREDICCIONES
     * 
     * GET http://localhost:8080/api/v1/predict/history?limit=50
     * 
     * Retorna las últimas predicciones realizadas.
     */
    @Operation(
        summary = "Historial de Predicciones",
        description = "Retorna las últimas predicciones realizadas"
    )
    @GetMapping(value = "/predict/history", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> getPredictionHistory(
            @RequestParam(defaultValue = "50") int limit) {
        
        log.info("Consultando historial de predicciones (limit: {})", limit);
        
        List<ChurnPrediction> history = predictionService.getPredictionHistory(limit);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "total", history.size(),
            "predictions", history
        ));
    }

    /**
     * 🧪 Endpoint de prueba
     * POST http://localhost:8080/api/v1/test
     */
    @Operation(summary = "Test", description = "Endpoint de prueba para verificar recepción de datos")
    @PostMapping(value = "/test", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> testEndpoint(
            @RequestBody(required = false) Map<String, Object> payload) {
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Datos recibidos correctamente",
                "data", payload != null ? payload : Map.of()
        ));
    }
}

