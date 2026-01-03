package com.churnsight.controller;

import com.churnsight.model.Customer;
import com.churnsight.service.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * Controller REST para gestionar clientes y subida de archivos CSV.
 * 
 * Endpoints disponibles:
 * - POST /api/v1/customers/upload-csv  → Subir archivo CSV (multipart/form-data)
 * - GET  /api/v1/customers             → Listar todos los clientes
 * - GET  /api/v1/customers/{id}        → Obtener cliente por customerID
 * - GET  /api/v1/customers/stats       → Obtener estadísticas
 * - GET  /api/v1/customers/high-risk   → Obtener clientes de alto riesgo
 * 
 * @author ChurnInsight Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/customers")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

    private final CustomerService customerService;

    /**
     * 📁 ENDPOINT PARA SUBIR CSV (multipart/form-data)
     * 
     * En Postman/Insomnia:
     * - Method: POST
     * - URL: http://localhost:8080/api/v1/customers/upload-csv
     * - Body: form-data
     *   - Key: "file" (tipo File)
     *   - Value: Seleccionar el archivo CSV
     */
    @PostMapping(value = "/upload-csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> uploadCsv(
            @RequestParam("file") MultipartFile file) {
        
        log.info("Recibiendo archivo CSV: {}", file.getOriginalFilename());
        
        // Validar que sea un archivo CSV
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "El archivo está vacío"
            ));
        }
        
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".csv")) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "El archivo debe ser un CSV"
            ));
        }

        // Procesar el CSV
        Map<String, Object> result = customerService.importCustomersFromCsv(file);
        
        if ((boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * 📋 Obtener todos los clientes
     * GET http://localhost:8080/api/v1/customers
     */
    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        List<Customer> customers = customerService.getAllCustomers();
        return ResponseEntity.ok(customers);
    }

    /**
     * 🔍 Obtener un cliente por su customerID
     * GET http://localhost:8080/api/v1/customers/{customerId}
     * Ejemplo: GET http://localhost:8080/api/v1/customers/7590-VHVEG
     */
    @GetMapping("/{customerId}")
    public ResponseEntity<?> getCustomerById(@PathVariable String customerId) {
        Customer customer = customerService.getCustomerById(customerId);
        
        if (customer == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(customer);
    }

    /**
     * 📊 Obtener estadísticas generales
     * GET http://localhost:8080/api/v1/customers/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = customerService.getStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * ⚠️ Obtener clientes de alto riesgo de churn
     * GET http://localhost:8080/api/v1/customers/high-risk
     */
    @GetMapping("/high-risk")
    public ResponseEntity<List<Customer>> getHighRiskCustomers() {
        List<Customer> highRisk = customerService.getHighRiskCustomers();
        return ResponseEntity.ok(highRisk);
    }
}
