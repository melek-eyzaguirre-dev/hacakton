package com.churnsight.service;

import com.churnsight.model.Customer;
import com.churnsight.repository.CustomerRepository;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio para gestionar clientes y procesar archivos CSV.
 * Contiene la lógica de negocio para importar datos del CSV a PostgreSQL.
 * 
 * @author ChurnInsight Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

    private final CustomerRepository customerRepository;

    /**
     * Procesa un archivo CSV y guarda los clientes en la base de datos.
     * 
     * @param file Archivo CSV subido (multipart/form-data)
     * @return Mapa con estadísticas de la importación
     */
    @Transactional
    public Map<String, Object> importCustomersFromCsv(MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        List<Customer> customersToSave = new ArrayList<>();
        int totalRows = 0;
        int savedRows = 0;
        int skippedRows = 0;
        List<String> errors = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            List<String[]> rows = reader.readAll();
            
            // La primera fila son los headers
            String[] headers = rows.get(0);
            log.info("Headers del CSV: {}", String.join(", ", headers));

            // Procesar cada fila (empezando desde la 1, saltando headers)
            for (int i = 1; i < rows.size(); i++) {
                totalRows++;
                String[] row = rows.get(i);
                
                try {
                    Customer customer = mapRowToCustomer(row);
                    
                    // Verificar si el cliente ya existe
                    if (!customerRepository.existsByCustomerId(customer.getCustomerId())) {
                        customersToSave.add(customer);
                        savedRows++;
                    } else {
                        skippedRows++;
                        log.debug("Cliente {} ya existe, saltando...", customer.getCustomerId());
                    }
                } catch (Exception e) {
                    errors.add("Fila " + (i + 1) + ": " + e.getMessage());
                    log.error("Error procesando fila {}: {}", i + 1, e.getMessage());
                }
            }

            // Guardar todos los clientes en batch
            if (!customersToSave.isEmpty()) {
                customerRepository.saveAll(customersToSave);
                log.info("Se guardaron {} clientes nuevos", savedRows);
            }

        } catch (IOException | CsvException e) {
            log.error("Error leyendo el archivo CSV: {}", e.getMessage());
            result.put("success", false);
            result.put("error", "Error leyendo el archivo: " + e.getMessage());
            return result;
        }

        // Preparar respuesta
        result.put("success", true);
        result.put("message", "Importación completada");
        result.put("totalRows", totalRows);
        result.put("savedRows", savedRows);
        result.put("skippedRows", skippedRows);
        result.put("errors", errors);
        
        return result;
    }

    /**
     * Mapea una fila del CSV a un objeto Customer.
     * 
     * Orden de columnas en el CSV:
     * 0: customerID, 1: gender, 2: SeniorCitizen, 3: Partner, 4: Dependents,
     * 5: tenure, 6: PhoneService, 7: MultipleLines, 8: InternetService,
     * 9: OnlineSecurity, 10: OnlineBackup, 11: DeviceProtection, 12: TechSupport,
     * 13: StreamingTV, 14: StreamingMovies, 15: Contract, 16: PaperlessBilling,
     * 17: PaymentMethod, 18: MonthlyCharges, 19: TotalCharges, 20: Churn
     */
    private Customer mapRowToCustomer(String[] row) {
        Customer customer = new Customer();
        
        customer.setCustomerId(row[0].trim());
        customer.setGender(row[1].trim());
        customer.setSeniorCitizen(parseInteger(row[2]));
        customer.setPartner(row[3].trim());
        customer.setDependents(row[4].trim());
        customer.setTenure(parseInteger(row[5]));
        customer.setPhoneService(row[6].trim());
        customer.setMultipleLines(row[7].trim());
        customer.setInternetService(row[8].trim());
        customer.setOnlineSecurity(row[9].trim());
        customer.setOnlineBackup(row[10].trim());
        customer.setDeviceProtection(row[11].trim());
        customer.setTechSupport(row[12].trim());
        customer.setStreamingTv(row[13].trim());
        customer.setStreamingMovies(row[14].trim());
        customer.setContract(row[15].trim());
        customer.setPaperlessBilling(row[16].trim());
        customer.setPaymentMethod(row[17].trim());
        customer.setMonthlyCharges(parseBigDecimal(row[18]));
        customer.setTotalCharges(parseBigDecimal(row[19]));
        customer.setChurn(row[20].trim());
        
        return customer;
    }

    /**
     * Parsea un String a Integer, manejando valores vacíos
     */
    private Integer parseInteger(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Parsea un String a BigDecimal, manejando valores vacíos
     */
    private BigDecimal parseBigDecimal(String value) {
        if (value == null || value.trim().isEmpty() || value.trim().equals(" ")) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    // ============================================================
    // MÉTODOS DE CONSULTA
    // ============================================================

    /**
     * Obtener todos los clientes
     */
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    /**
     * Obtener cliente por ID
     */
    public Customer getCustomerById(String customerId) {
        return customerRepository.findByCustomerId(customerId)
                .orElse(null);
    }

    /**
     * Obtener estadísticas generales
     */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long total = customerRepository.count();
        long churnYes = customerRepository.countByChurn("Yes");
        long churnNo = customerRepository.countByChurn("No");
        
        stats.put("totalCustomers", total);
        stats.put("churnYes", churnYes);
        stats.put("churnNo", churnNo);
        stats.put("churnRate", total > 0 ? (double) churnYes / total * 100 : 0);
        
        return stats;
    }

    /**
     * Obtener clientes de alto riesgo
     */
    public List<Customer> getHighRiskCustomers() {
        return customerRepository.findHighRiskCustomers();
    }
}
