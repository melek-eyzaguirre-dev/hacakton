package com.churnsight.repository;

import com.churnsight.model.ChurnPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio para operaciones CRUD de ChurnPrediction.
 * Permite consultar historial de predicciones y medir impacto.
 * 
 * @author ChurnInsight Team
 * @version 1.0
 */
@Repository
public interface ChurnPredictionRepository extends JpaRepository<ChurnPrediction, Long> {

    /**
     * Buscar predicciones por customer ID
     */
    List<ChurnPrediction> findByCustomerId(String customerId);

    /**
     * Buscar predicciones por nivel de riesgo
     */
    List<ChurnPrediction> findByRiskLevel(String riskLevel);

    /**
     * Contar predicciones por nivel de riesgo
     */
    long countByRiskLevel(String riskLevel);

    /**
     * Buscar predicciones en un rango de fechas
     */
    List<ChurnPrediction> findByPredictionDateBetween(LocalDateTime start, LocalDateTime end);

    /**
     * Obtener últimas N predicciones ordenadas por fecha
     */
    @Query("SELECT p FROM ChurnPrediction p ORDER BY p.predictionDate DESC LIMIT :limit")
    List<ChurnPrediction> findTopByOrderByPredictionDateDesc(@Param("limit") int limit);

    /**
     * Buscar predicciones donde se tomó acción de retención
     */
    List<ChurnPrediction> findByRetentionActionTakenTrue();

    /**
     * Buscar predicciones de alto riesgo sin acción tomada
     */
    @Query("SELECT p FROM ChurnPrediction p WHERE p.riskLevel IN ('CRÍTICO', 'ALTO') " +
           "AND (p.retentionActionTaken IS NULL OR p.retentionActionTaken = false)")
    List<ChurnPrediction> findHighRiskWithoutAction();

    /**
     * Estadísticas de precisión del modelo
     * (Comparar predicciones vs resultado real)
     */
    @Query("SELECT " +
           "SUM(CASE WHEN p.willChurn = true AND p.actualChurn = true THEN 1 ELSE 0 END) as truePositive, " +
           "SUM(CASE WHEN p.willChurn = true AND p.actualChurn = false THEN 1 ELSE 0 END) as falsePositive, " +
           "SUM(CASE WHEN p.willChurn = false AND p.actualChurn = true THEN 1 ELSE 0 END) as falseNegative, " +
           "SUM(CASE WHEN p.willChurn = false AND p.actualChurn = false THEN 1 ELSE 0 END) as trueNegative " +
           "FROM ChurnPrediction p WHERE p.actualChurn IS NOT NULL")
    Object[] getModelAccuracyStats();

    /**
     * Contar predicciones por mes (para dashboard)
     */
    @Query("SELECT YEAR(p.predictionDate), MONTH(p.predictionDate), COUNT(p) " +
           "FROM ChurnPrediction p GROUP BY YEAR(p.predictionDate), MONTH(p.predictionDate) " +
           "ORDER BY YEAR(p.predictionDate) DESC, MONTH(p.predictionDate) DESC")
    List<Object[]> countPredictionsByMonth();
}
