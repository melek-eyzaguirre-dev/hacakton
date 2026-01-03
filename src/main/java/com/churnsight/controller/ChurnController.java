package com.churnsight.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Controller básico para verificación de salud y estado de la API.
 * 
 * La lógica principal de predicción está en PredictController.
 * 
 * @author ChurnInsight Team
 * @version 2.0
 */
@RestController
@CrossOrigin(origins = "*")
@Tag(name = "🏥 Health Check", description = "Verificación del estado de la API")
public class ChurnController {

    /**
     * Endpoint raíz de bienvenida
     */
    @Operation(summary = "Bienvenida", description = "Página de bienvenida de la API")
    @GetMapping(value = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> welcome() {
        return ResponseEntity.ok(Map.of(
            "nombre", "ChurnInsight API",
            "version", "1.0.0",
            "descripcion", "API de predicción de churn para telecomunicaciones",
            "documentacion", "http://localhost:8080/swagger-ui.html",
            "endpoints", Map.of(
                "prediccion", "POST /api/v1/predict",
                "priorizados", "GET /api/v1/predict/prioritized",
                "dashboard", "GET /api/v1/predict/dashboard",
                "historial", "GET /api/v1/predict/history",
                "clientes", "GET /api/v1/customers"
            )
        ));
    }

    /**
     * Endpoint de salud (health check)
     */
    @Operation(summary = "Health Check", description = "Verifica que la API esté funcionando")
    @GetMapping(value = "/api/v1/health", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
            "success", true,
            "status", "UP",
            "mensaje", "✅ ChurnInsight API está funcionando correctamente",
            "timestamp", LocalDateTime.now().toString(),
            "version", "1.0.0"
        ));
    }
}
