package com.churnsight.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad JPA que representa un cliente del dataset de Telco Customer Churn.
 * Esta tabla almacena todos los datos de los clientes importados del CSV.
 * 
 * @author ChurnInsight Team
 * @version 1.0
 */
@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * ID único del cliente del CSV
     * Ejemplo: "7590-VHVEG"
     */
    @Column(name = "customer_id", unique = true)
    private String customerId;

    // ============================================================
    // INFORMACIÓN DEMOGRÁFICA
    // ============================================================
    
    @Column(name = "gender")
    private String gender;

    @Column(name = "senior_citizen")
    private Integer seniorCitizen;

    @Column(name = "partner")
    private String partner;

    @Column(name = "dependents")
    private String dependents;

    // ============================================================
    // INFORMACIÓN DE SERVICIO
    // ============================================================
    
    @Column(name = "tenure")
    private Integer tenure;

    @Column(name = "phone_service")
    private String phoneService;

    @Column(name = "multiple_lines")
    private String multipleLines;

    @Column(name = "internet_service")
    private String internetService;

    @Column(name = "online_security")
    private String onlineSecurity;

    @Column(name = "online_backup")
    private String onlineBackup;

    @Column(name = "device_protection")
    private String deviceProtection;

    @Column(name = "tech_support")
    private String techSupport;

    @Column(name = "streaming_tv")
    private String streamingTv;

    @Column(name = "streaming_movies")
    private String streamingMovies;

    // ============================================================
    // INFORMACIÓN DE CONTRATO Y PAGOS
    // ============================================================
    
    @Column(name = "contract")
    private String contract;

    @Column(name = "paperless_billing")
    private String paperlessBilling;

    @Column(name = "payment_method")
    private String paymentMethod;

    @Column(name = "monthly_charges", precision = 10, scale = 2)
    private BigDecimal monthlyCharges;

    @Column(name = "total_charges", precision = 10, scale = 2)
    private BigDecimal totalCharges;

    // ============================================================
    // TARGET: CHURN (¿El cliente se fue?)
    // ============================================================
    
    @Column(name = "churn")
    private String churn;

    // ============================================================
    // METADATOS
    // ============================================================
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
