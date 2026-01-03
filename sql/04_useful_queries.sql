-- ============================================================
-- SCRIPT 4: CONSULTAS ÚTILES
-- ============================================================
-- Consultas para verificar y explorar los datos

-- Ver todos los clientes
SELECT * FROM customers ORDER BY id;

-- Ver todas las predicciones
SELECT * FROM churn_predictions ORDER BY prediction_date DESC;

-- Clientes por nivel de riesgo
SELECT 
    cp.risk_level,
    COUNT(*) as cantidad,
    ROUND(AVG(cp.churn_probability), 2) as probabilidad_promedio
FROM churn_predictions cp
GROUP BY cp.risk_level
ORDER BY probabilidad_promedio DESC;

-- Clientes de alto riesgo con detalles
SELECT 
    c.customer_id,
    c.gender,
    c.tenure,
    c.contract,
    c.monthly_charges,
    cp.churn_probability,
    cp.risk_level
FROM customers c
JOIN churn_predictions cp ON c.customer_id = cp.customer_id
WHERE cp.risk_level IN ('CRÍTICO', 'ALTO')
ORDER BY cp.churn_probability DESC;

-- Distribución por tipo de contrato
SELECT 
    contract,
    COUNT(*) as total,
    SUM(CASE WHEN churn = 'Yes' THEN 1 ELSE 0 END) as abandonaron,
    ROUND(100.0 * SUM(CASE WHEN churn = 'Yes' THEN 1 ELSE 0 END) / COUNT(*), 2) as tasa_abandono
FROM customers
GROUP BY contract
ORDER BY tasa_abandono DESC;

-- Top 10 clientes con mayor probabilidad de abandono
SELECT 
    c.customer_id,
    c.tenure as meses_cliente,
    c.contract as tipo_contrato,
    c.monthly_charges as cargo_mensual,
    cp.churn_probability as prob_abandono,
    cp.risk_level as nivel_riesgo
FROM customers c
JOIN churn_predictions cp ON c.customer_id = cp.customer_id
ORDER BY cp.churn_probability DESC
LIMIT 10;
