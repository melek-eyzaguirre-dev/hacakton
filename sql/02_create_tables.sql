-- ============================================================
-- SCRIPT 2: CREAR TABLAS
-- ============================================================
-- Ejecutar este script DESPUÉS de crear la base de datos
-- En pgAdmin 4: Conectarse a churnsight_db > Query Tool

-- ============================================================
-- TABLA: customers
-- Almacena la información de clientes importados del CSV
-- ============================================================
CREATE TABLE IF NOT EXISTS customers (
    id BIGSERIAL PRIMARY KEY,
    customer_id VARCHAR(50) UNIQUE,
    
    -- Información demográfica
    gender VARCHAR(20),
    senior_citizen INTEGER,
    partner VARCHAR(10),
    dependents VARCHAR(10),
    
    -- Información de servicio
    tenure INTEGER,
    phone_service VARCHAR(10),
    multiple_lines VARCHAR(50),
    internet_service VARCHAR(50),
    online_security VARCHAR(50),
    online_backup VARCHAR(50),
    device_protection VARCHAR(50),
    tech_support VARCHAR(50),
    streaming_tv VARCHAR(50),
    streaming_movies VARCHAR(50),
    
    -- Información de contrato y pagos
    contract VARCHAR(50),
    paperless_billing VARCHAR(10),
    payment_method VARCHAR(100),
    monthly_charges DECIMAL(10, 2),
    total_charges DECIMAL(10, 2),
    
    -- Target: Churn
    churn VARCHAR(10),
    
    -- Metadatos
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Índices para mejorar rendimiento
CREATE INDEX IF NOT EXISTS idx_customers_customer_id ON customers(customer_id);
CREATE INDEX IF NOT EXISTS idx_customers_churn ON customers(churn);
CREATE INDEX IF NOT EXISTS idx_customers_contract ON customers(contract);
CREATE INDEX IF NOT EXISTS idx_customers_tenure ON customers(tenure);

-- ============================================================
-- TABLA: churn_predictions
-- Historial de predicciones para medir impacto de acciones
-- ============================================================
CREATE TABLE IF NOT EXISTS churn_predictions (
    id BIGSERIAL PRIMARY KEY,
    customer_id VARCHAR(50),
    
    -- Datos de la predicción
    churn_probability DECIMAL(5, 2),
    risk_level VARCHAR(20),
    will_churn BOOLEAN,
    
    -- Snapshot de datos al momento de predicción
    contract VARCHAR(50),
    tenure INTEGER,
    monthly_charges DECIMAL(10, 2),
    
    -- Fechas
    prediction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Acciones de retención
    retention_action_taken BOOLEAN DEFAULT FALSE,
    action_description VARCHAR(500),
    action_date TIMESTAMP,
    
    -- Resultado real (para medir precisión)
    actual_churn BOOLEAN,
    outcome_date TIMESTAMP
);

-- Índices para predicciones
CREATE INDEX IF NOT EXISTS idx_predictions_customer_id ON churn_predictions(customer_id);
CREATE INDEX IF NOT EXISTS idx_predictions_risk_level ON churn_predictions(risk_level);
CREATE INDEX IF NOT EXISTS idx_predictions_date ON churn_predictions(prediction_date);

-- ============================================================
-- COMENTARIOS EN TABLAS
-- ============================================================
COMMENT ON TABLE customers IS 'Clientes importados del dataset Telco Customer Churn';
COMMENT ON TABLE churn_predictions IS 'Historial de predicciones de abandono';

COMMENT ON COLUMN customers.customer_id IS 'ID único del cliente del CSV (ej: 7590-VHVEG)';
COMMENT ON COLUMN customers.senior_citizen IS '1 = es ciudadano senior, 0 = no';
COMMENT ON COLUMN customers.tenure IS 'Meses que lleva el cliente con la empresa';
COMMENT ON COLUMN customers.churn IS 'Yes = abandonó, No = sigue siendo cliente';

COMMENT ON COLUMN churn_predictions.churn_probability IS 'Probabilidad de abandono (0-100)';
COMMENT ON COLUMN churn_predictions.risk_level IS 'CRÍTICO, ALTO, MEDIO, BAJO';
COMMENT ON COLUMN churn_predictions.actual_churn IS 'Resultado real para validar predicción';
