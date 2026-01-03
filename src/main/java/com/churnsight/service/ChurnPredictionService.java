package com.churnsight.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.churnsight.dto.ChurnPredictionRequest;
import com.churnsight.dto.ChurnPredictionResponse;
import com.churnsight.model.ChurnPrediction;
import com.churnsight.model.Customer;
import com.churnsight.repository.ChurnPredictionRepository;
import com.churnsight.repository.CustomerRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 🎯 SERVICIO DE PREDICCIÓN DE CHURN
 * 
 * Este servicio implementa un algoritmo basado en reglas de negocio para
 * predecir la probabilidad de que un cliente cancele su servicio.
 * 
 * OBJETIVOS DEL HACKATHON:
 * 1. Identificar clientes con riesgo de churn (cancelación)
 * 2. Priorizar acciones de retención (ofertas, contactos, bonos)
 * 3. Medir el impacto de estas acciones a lo largo del tiempo
 * 
 * @author ChurnInsight Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChurnPredictionService {

    private final CustomerRepository customerRepository;
    private final ChurnPredictionRepository predictionRepository;

    // ============================================================
    // PESOS DEL ALGORITMO DE PREDICCIÓN
    // Basados en análisis de datos de telecomunicaciones
    // ============================================================
    
    private static final double PESO_CONTRATO = 30.0;      // Tipo de contrato es MUY importante
    private static final double PESO_TENURE = 25.0;        // Antigüedad del cliente
    private static final double PESO_SERVICIOS = 15.0;     // Servicios adicionales
    private static final double PESO_SOPORTE = 15.0;       // Uso de soporte técnico
    private static final double PESO_FACTURACION = 10.0;   // Método de pago/facturación
    private static final double PESO_DEMOGRAFICO = 5.0;    // Factores demográficos

    /**
     * 🔮 PREDECIR RIESGO DE CHURN PARA UN CLIENTE
     * 
     * Calcula la probabilidad de churn basándose en múltiples factores:
     * - Tipo de contrato (mes a mes = mayor riesgo)
     * - Antigüedad (tenure bajo = mayor riesgo)
     * - Servicios de protección (sin ellos = mayor riesgo)
     * - Método de pago (electrónico = mayor riesgo)
     * 
     * FORMATO DE RESPUESTA HACKATHON:
     * {
     *   "prevision": "Va a cancelar",
     *   "probabilidad": 0.81
     * }
     * 
     * @param request Datos del cliente a evaluar
     * @return Respuesta con probabilidad y recomendaciones
     */
    @Transactional
    public ChurnPredictionResponse predictChurn(ChurnPredictionRequest request) {
        log.info("Calculando predicción de churn para cliente: {}", request.getCustomerID());
        
        // Calcular score de riesgo (0-100)
        double riskScore = calculateRiskScore(request);
        
        // Convertir a probabilidad (0.0 - 1.0) para el hackathon
        double probabilidad = riskScore / 100.0;
        
        // Determinar previsión en español para el hackathon
        String prevision = probabilidad >= 0.5 ? "Va a cancelar" : "Va a continuar";
        
        // Determinar nivel de riesgo
        String nivelRiesgo = determineRiskLevel(riskScore);
        
        // Generar recomendaciones de retención
        List<String> recomendaciones = generateRecommendations(request, riskScore);
        
        // Calcular factores de riesgo detallados
        Map<String, Object> detallesRiesgo = analyzeRiskFactors(request);
        
        // Obtener top 3 factores más relevantes
        List<String> factoresRelevantes = getTopRiskFactors(request);
        
        // Guardar predicción en base de datos
        ChurnPrediction prediction = savePrediction(request, riskScore, nivelRiesgo);
        
        // Construir respuesta con formato del hackathon
        return ChurnPredictionResponse.builder()
                // Campos REQUERIDOS del hackathon
                .prevision(prevision)
                .probabilidad(Math.round(probabilidad * 100.0) / 100.0) // Redondear a 2 decimales
                // Campos adicionales (valor agregado)
                .customerId(request.getCustomerID())
                .nivelRiesgo(nivelRiesgo)
                .recomendaciones(recomendaciones)
                .factoresRelevantes(factoresRelevantes)
                .detallesRiesgo(detallesRiesgo)
                // Metadatos
                .prediccionId(prediction.getId())
                .fechaPrediccion(LocalDateTime.now())
                .success(true)
                .mensaje(String.format("Predicción completada: %s con probabilidad %.0f%%", 
                    prevision, probabilidad * 100))
                .build();
    }

    /**
     * 🎯 Obtener los TOP 3 factores de riesgo más relevantes
     * (Requisito de explicabilidad del hackathon)
     */
    private List<String> getTopRiskFactors(ChurnPredictionRequest req) {
        List<Map.Entry<String, Double>> factors = new ArrayList<>();
        
        // Calcular contribución de cada factor
        factors.add(Map.entry("Tipo de contrato (" + req.getContract() + ")", 
            calculateContractRisk(req.getContract()) * PESO_CONTRATO / 100));
        factors.add(Map.entry("Antigüedad (" + req.getTenure() + " meses)", 
            calculateTenureRisk(req.getTenure()) * PESO_TENURE / 100));
        factors.add(Map.entry("Servicios de protección", 
            calculateServicesRisk(req) * PESO_SERVICIOS / 100));
        factors.add(Map.entry("Soporte técnico", 
            calculateSupportRisk(req) * PESO_SOPORTE / 100));
        factors.add(Map.entry("Método de facturación", 
            calculateBillingRisk(req) * PESO_FACTURACION / 100));
        
        // Ordenar por impacto y tomar top 3
        return factors.stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .limit(3)
            .map(e -> String.format("%s (%.1f%% impacto)", e.getKey(), e.getValue()))
            .toList();
    }

    /**
     * 📊 CALCULAR SCORE DE RIESGO (0-100)
     * 
     * Algoritmo ponderado que analiza múltiples factores
     */
    private double calculateRiskScore(ChurnPredictionRequest req) {
        double score = 0.0;
        
        // 1️⃣ FACTOR CONTRATO (30% del peso total)
        score += calculateContractRisk(req.getContract()) * (PESO_CONTRATO / 100);
        
        // 2️⃣ FACTOR TENURE/ANTIGÜEDAD (25% del peso total)
        score += calculateTenureRisk(req.getTenure()) * (PESO_TENURE / 100);
        
        // 3️⃣ FACTOR SERVICIOS DE PROTECCIÓN (15% del peso total)
        score += calculateServicesRisk(req) * (PESO_SERVICIOS / 100);
        
        // 4️⃣ FACTOR SOPORTE TÉCNICO (15% del peso total)
        score += calculateSupportRisk(req) * (PESO_SOPORTE / 100);
        
        // 5️⃣ FACTOR FACTURACIÓN (10% del peso total)
        score += calculateBillingRisk(req) * (PESO_FACTURACION / 100);
        
        // 6️⃣ FACTOR DEMOGRÁFICO (5% del peso total)
        score += calculateDemographicRisk(req) * (PESO_DEMOGRAFICO / 100);
        
        // Asegurar que esté entre 0 y 100
        return Math.max(0, Math.min(100, score));
    }

    /**
     * 📋 Riesgo por tipo de contrato
     * Month-to-month: ALTO riesgo (pueden irse en cualquier momento)
     * One year: MEDIO riesgo
     * Two year: BAJO riesgo (compromiso a largo plazo)
     */
    private double calculateContractRisk(String contract) {
        if (contract == null) return 50.0;
        
        return switch (contract.toLowerCase()) {
            case "month-to-month" -> 90.0;  // ⚠️ MUY ALTO RIESGO
            case "one year" -> 40.0;        // Riesgo moderado
            case "two year" -> 15.0;        // Bajo riesgo
            default -> 50.0;
        };
    }

    /**
     * ⏰ Riesgo por antigüedad (tenure)
     * Clientes nuevos (<12 meses) tienen MAYOR probabilidad de cancelar
     * Clientes leales (>36 meses) tienen MENOR probabilidad
     */
    private double calculateTenureRisk(Integer tenure) {
        if (tenure == null) return 50.0;
        
        if (tenure <= 6) return 95.0;       // ⚠️ Muy nuevo = muy alto riesgo
        if (tenure <= 12) return 75.0;      // Nuevo = alto riesgo
        if (tenure <= 24) return 50.0;      // Moderado
        if (tenure <= 36) return 30.0;      // Cliente establecido
        if (tenure <= 48) return 20.0;      // Cliente leal
        return 10.0;                         // Cliente muy leal (>4 años)
    }

    /**
     * 🛡️ Riesgo por servicios de protección
     * Sin OnlineSecurity, OnlineBackup, DeviceProtection = MAYOR riesgo
     * (menos "atado" a la empresa)
     */
    private double calculateServicesRisk(ChurnPredictionRequest req) {
        int servicesCount = 0;
        
        // Contar servicios de protección activos
        if ("Yes".equalsIgnoreCase(req.getOnlineSecurity())) servicesCount++;
        if ("Yes".equalsIgnoreCase(req.getOnlineBackup())) servicesCount++;
        if ("Yes".equalsIgnoreCase(req.getDeviceProtection())) servicesCount++;
        
        // Más servicios = menor riesgo (más "atado" a la empresa)
        if (servicesCount >= 3) return 10.0;
        if (servicesCount == 2) return 30.0;
        if (servicesCount == 1) return 50.0;
        return 85.0; // Sin servicios de protección = alto riesgo
    }

    /**
     * 🔧 Riesgo por uso de soporte técnico
     * Sin TechSupport = mayor riesgo (menos engagement)
     */
    private double calculateSupportRisk(ChurnPredictionRequest req) {
        if ("Yes".equalsIgnoreCase(req.getTechSupport())) {
            return 25.0; // Usa soporte = más conectado con la empresa
        }
        return 70.0; // No usa soporte = menos engagement
    }

    /**
     * 💳 Riesgo por facturación
     * Electronic check = MAYOR riesgo (datos históricos lo demuestran)
     * Factura en papel = menor riesgo
     */
    private double calculateBillingRisk(ChurnPredictionRequest req) {
        double risk = 0.0;
        
        // Método de pago
        if (req.getPaymentMethod() != null) {
            if (req.getPaymentMethod().toLowerCase().contains("electronic check")) {
                risk += 80.0;
            } else if (req.getPaymentMethod().toLowerCase().contains("mailed check")) {
                risk += 30.0;
            } else {
                risk += 40.0; // Otros métodos (tarjeta, banco)
            }
        } else {
            risk += 50.0;
        }
        
        // Facturación sin papel
        if ("Yes".equalsIgnoreCase(req.getPaperlessBilling())) {
            risk += 10.0; // Ligeramente más riesgo
        }
        
        return Math.min(100, risk);
    }

    /**
     * 👤 Riesgo demográfico
     * Senior citizen y sin dependientes = ligeramente mayor riesgo
     */
    private double calculateDemographicRisk(ChurnPredictionRequest req) {
        double risk = 50.0;
        
        if (req.getSeniorCitizen() != null && req.getSeniorCitizen() == 1) {
            risk += 15.0;
        }
        
        if ("No".equalsIgnoreCase(req.getPartner())) {
            risk += 10.0;
        }
        
        if ("No".equalsIgnoreCase(req.getDependents())) {
            risk += 5.0;
        }
        
        return Math.min(100, risk);
    }

    /**
     * 🏷️ Determinar nivel de riesgo en texto
     */
    private String determineRiskLevel(double score) {
        if (score >= 75) return "CRÍTICO";
        if (score >= 50) return "ALTO";
        if (score >= 25) return "MEDIO";
        return "BAJO";
    }

    /**
     * 💡 GENERAR RECOMENDACIONES DE RETENCIÓN
     * 
     * Basado en el perfil del cliente, sugiere acciones específicas
     * para reducir el riesgo de churn
     */
    private List<String> generateRecommendations(ChurnPredictionRequest req, double riskScore) {
        List<String> recommendations = new ArrayList<>();
        
        // Recomendaciones por tipo de contrato
        if ("Month-to-month".equalsIgnoreCase(req.getContract())) {
            recommendations.add("🎯 PRIORITARIO: Ofrecer descuento del 15-20% por cambiar a contrato anual");
            recommendations.add("📞 Contactar proactivamente para entender necesidades");
        }
        
        // Recomendaciones por tenure
        if (req.getTenure() != null && req.getTenure() <= 12) {
            recommendations.add("🎁 Ofrecer beneficios de bienvenida extendidos");
            recommendations.add("📧 Incluir en programa de onboarding personalizado");
        }
        
        // Recomendaciones por servicios
        if ("No".equalsIgnoreCase(req.getOnlineSecurity())) {
            recommendations.add("🛡️ Ofrecer prueba gratuita de Online Security por 3 meses");
        }
        if ("No".equalsIgnoreCase(req.getTechSupport())) {
            recommendations.add("🔧 Ofrecer Tech Support premium con descuento");
        }
        if ("No".equalsIgnoreCase(req.getOnlineBackup())) {
            recommendations.add("💾 Promocionar Online Backup con 50% descuento primer año");
        }
        
        // Recomendaciones por método de pago
        if (req.getPaymentMethod() != null && 
            req.getPaymentMethod().toLowerCase().contains("electronic check")) {
            recommendations.add("💳 Incentivar cambio a pago automático con tarjeta (5% descuento)");
        }
        
        // Recomendaciones generales por nivel de riesgo
        if (riskScore >= 75) {
            recommendations.add("⚠️ ALERTA: Asignar a ejecutivo de retención dedicado");
            recommendations.add("📱 Llamada de satisfacción en las próximas 48 horas");
        } else if (riskScore >= 50) {
            recommendations.add("📊 Incluir en campaña de fidelización mensual");
            recommendations.add("🎉 Enviar ofertas personalizadas por email");
        }
        
        return recommendations;
    }

    /**
     * 📈 ANALIZAR FACTORES DE RIESGO DETALLADOS
     */
    private Map<String, Object> analyzeRiskFactors(ChurnPredictionRequest req) {
        Map<String, Object> factors = new LinkedHashMap<>();
        
        factors.put("contrato", Map.of(
            "valor", req.getContract() != null ? req.getContract() : "N/A",
            "riesgo", calculateContractRisk(req.getContract()),
            "peso", PESO_CONTRATO + "%"
        ));
        
        factors.put("antiguedad", Map.of(
            "valor", req.getTenure() != null ? req.getTenure() + " meses" : "N/A",
            "riesgo", calculateTenureRisk(req.getTenure()),
            "peso", PESO_TENURE + "%"
        ));
        
        factors.put("serviciosProteccion", Map.of(
            "onlineSecurity", req.getOnlineSecurity(),
            "onlineBackup", req.getOnlineBackup(),
            "deviceProtection", req.getDeviceProtection(),
            "riesgo", calculateServicesRisk(req),
            "peso", PESO_SERVICIOS + "%"
        ));
        
        factors.put("soporteTecnico", Map.of(
            "valor", req.getTechSupport() != null ? req.getTechSupport() : "N/A",
            "riesgo", calculateSupportRisk(req),
            "peso", PESO_SOPORTE + "%"
        ));
        
        factors.put("facturacion", Map.of(
            "metodoPago", req.getPaymentMethod() != null ? req.getPaymentMethod() : "N/A",
            "facturaSinPapel", req.getPaperlessBilling(),
            "riesgo", calculateBillingRisk(req),
            "peso", PESO_FACTURACION + "%"
        ));
        
        return factors;
    }

    /**
     * 💾 Guardar predicción en base de datos
     */
    private ChurnPrediction savePrediction(ChurnPredictionRequest req, double riskScore, String riskLevel) {
        ChurnPrediction prediction = new ChurnPrediction();
        prediction.setCustomerId(req.getCustomerID());
        prediction.setChurnProbability(BigDecimal.valueOf(riskScore).setScale(2, RoundingMode.HALF_UP));
        prediction.setRiskLevel(riskLevel);
        prediction.setWillChurn(riskScore >= 50.0);
        prediction.setContract(req.getContract());
        prediction.setTenure(req.getTenure());
        prediction.setMonthlyCharges(req.getMonthlyCharges() != null ? 
            BigDecimal.valueOf(req.getMonthlyCharges()) : null);
        prediction.setPredictionDate(LocalDateTime.now());
        
        return predictionRepository.save(prediction);
    }

    // ============================================================
    // 📊 MÉTODOS PARA ANÁLISIS Y REPORTES
    // ============================================================

    /**
     * Obtener clientes priorizados por riesgo de churn
     * (Para que el equipo de retención sepa a quién contactar primero)
     */
    public List<Map<String, Object>> getCustomersPrioritizedByRisk() {
        List<Customer> customers = customerRepository.findAll();
        
        return customers.stream()
            .map(this::customerToRiskAssessment)
            .sorted((a, b) -> Double.compare(
                (Double) b.get("riskScore"), 
                (Double) a.get("riskScore")
            ))
            .limit(100) // Top 100 más riesgosos
            .collect(Collectors.toList());
    }

    /**
     * Convertir Customer a evaluación de riesgo
     */
    private Map<String, Object> customerToRiskAssessment(Customer customer) {
        ChurnPredictionRequest req = customerToRequest(customer);
        double riskScore = calculateRiskScore(req);
        
        Map<String, Object> assessment = new LinkedHashMap<>();
        assessment.put("customerId", customer.getCustomerId());
        assessment.put("riskScore", riskScore);
        assessment.put("riskLevel", determineRiskLevel(riskScore));
        assessment.put("contract", customer.getContract());
        assessment.put("tenure", customer.getTenure());
        assessment.put("monthlyCharges", customer.getMonthlyCharges());
        assessment.put("recommendations", generateRecommendations(req, riskScore));
        
        return assessment;
    }

    /**
     * Convertir Customer entity a Request DTO
     */
    private ChurnPredictionRequest customerToRequest(Customer c) {
        ChurnPredictionRequest req = new ChurnPredictionRequest();
        req.setCustomerID(c.getCustomerId());
        req.setGender(c.getGender());
        req.setSeniorCitizen(c.getSeniorCitizen());
        req.setPartner(c.getPartner());
        req.setDependents(c.getDependents());
        req.setTenure(c.getTenure());
        req.setPhoneService(c.getPhoneService());
        req.setMultipleLines(c.getMultipleLines());
        req.setInternetService(c.getInternetService());
        req.setOnlineSecurity(c.getOnlineSecurity());
        req.setOnlineBackup(c.getOnlineBackup());
        req.setDeviceProtection(c.getDeviceProtection());
        req.setTechSupport(c.getTechSupport());
        req.setStreamingTV(c.getStreamingTv());
        req.setStreamingMovies(c.getStreamingMovies());
        req.setContract(c.getContract());
        req.setPaperlessBilling(c.getPaperlessBilling());
        req.setPaymentMethod(c.getPaymentMethod());
        req.setMonthlyCharges(c.getMonthlyCharges() != null ? 
            c.getMonthlyCharges().doubleValue() : null);
        req.setTotalCharges(c.getTotalCharges() != null ? 
            c.getTotalCharges().doubleValue() : null);
        return req;
    }

    /**
     * 📈 Obtener métricas del dashboard
     */
    public Map<String, Object> getDashboardMetrics() {
        Map<String, Object> metrics = new LinkedHashMap<>();
        
        long totalCustomers = customerRepository.count();
        long churnedCustomers = customerRepository.countByChurn("Yes");
        long activeCustomers = customerRepository.countByChurn("No");
        
        // Métricas básicas
        metrics.put("totalCustomers", totalCustomers);
        metrics.put("churnedCustomers", churnedCustomers);
        metrics.put("activeCustomers", activeCustomers);
        metrics.put("churnRate", totalCustomers > 0 ? 
            (double) churnedCustomers / totalCustomers * 100 : 0);
        
        // Distribución por riesgo (de clientes activos)
        List<Customer> activeList = customerRepository.findByChurn("No");
        long critical = 0, high = 0, medium = 0, low = 0;
        
        for (Customer c : activeList) {
            double score = calculateRiskScore(customerToRequest(c));
            if (score >= 75) critical++;
            else if (score >= 50) high++;
            else if (score >= 25) medium++;
            else low++;
        }
        
        metrics.put("riskDistribution", Map.of(
            "critical", critical,
            "high", high,
            "medium", medium,
            "low", low
        ));
        
        // Métricas de predicciones realizadas
        metrics.put("totalPredictions", predictionRepository.count());
        
        return metrics;
    }

    /**
     * Obtener historial de predicciones
     */
    public List<ChurnPrediction> getPredictionHistory(int limit) {
        return predictionRepository.findTopByOrderByPredictionDateDesc(limit);
    }
}
