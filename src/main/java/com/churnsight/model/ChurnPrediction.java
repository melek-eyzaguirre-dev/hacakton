package com.churnsight.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad JPA para guardar el historial de predicciones.
 * Permite medir el impacto de las acciones de retención a lo largo del tiempo.
 * 
 * OBJETIVO 3 DEL HACKATHON: Medir el impacto de acciones a lo largo del tiempo
 * 
 * @author ChurnInsight Team
 * @version 1.0
 */
@Entity
@Table(name = "churn_predictions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChurnPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * ID del cliente evaluado
     */
    @Column(name = "customer_id")
    private String customerId;

    /**
     * Probabilidad de churn calculada (0-100)
     */
    @Column(name = "churn_probability", precision = 5, scale = 2)
    private BigDecimal churnProbability;

    /**
     * Nivel de riesgo: CRÍTICO, ALTO, MEDIO, BAJO
     */
    @Column(name = "risk_level")
    private String riskLevel;

    /**
     * Predicción binaria: ¿Se irá el cliente?
     */
    @Column(name = "will_churn")
    private Boolean willChurn;

    /**
     * Tipo de contrato al momento de la predicción
     */
    @Column(name = "contract")
    private String contract;

    /**
     * Tenure al momento de la predicción
     */
    @Column(name = "tenure")
    private Integer tenure;

    /**
     * Cargo mensual al momento de la predicción
     */
    @Column(name = "monthly_charges", precision = 10, scale = 2)
    private BigDecimal monthlyCharges;

    /**
     * Fecha y hora de la predicción
     */
    @Column(name = "prediction_date")
    private LocalDateTime predictionDate;

    /**
     * ¿Se tomó alguna acción de retención?
     */
    @Column(name = "retention_action_taken")
    private Boolean retentionActionTaken;

    /**
     * Descripción de la acción tomada
     */
    @Column(name = "action_description", length = 500)
    private String actionDescription;

    /**
     * Fecha de la acción de retención
     */
    @Column(name = "action_date")
    private LocalDateTime actionDate;

    /**
     * Resultado: ¿El cliente realmente canceló?
     * (Se actualiza después para medir precisión)
     */
    @Column(name = "actual_churn")
    private Boolean actualChurn;

    /**
     * Fecha de actualización del resultado real
     */
    @Column(name = "outcome_date")
    private LocalDateTime outcomeDate;

    @PrePersist
    protected void onCreate() {
        if (predictionDate == null) {
            predictionDate = LocalDateTime.now();
        }
    }
}
