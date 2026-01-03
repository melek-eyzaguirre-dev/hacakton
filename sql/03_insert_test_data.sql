-- ============================================================
-- SCRIPT 3: DATOS DE PRUEBA
-- ============================================================
-- Ejecutar después de crear las tablas
-- Estos son datos de ejemplo basados en el dataset Telco Customer Churn

-- Limpiar datos existentes (opcional)
-- TRUNCATE TABLE churn_predictions RESTART IDENTITY;
-- TRUNCATE TABLE customers RESTART IDENTITY CASCADE;

-- ============================================================
-- INSERTAR CLIENTES DE PRUEBA
-- ============================================================

-- Cliente de ALTO RIESGO (contrato mes a mes, poco tenure)
INSERT INTO customers (
    customer_id, gender, senior_citizen, partner, dependents,
    tenure, phone_service, multiple_lines, internet_service,
    online_security, online_backup, device_protection, tech_support,
    streaming_tv, streaming_movies, contract, paperless_billing,
    payment_method, monthly_charges, total_charges, churn
) VALUES (
    '7590-VHVEG', 'Female', 0, 'Yes', 'No',
    1, 'No', 'No phone service', 'DSL',
    'No', 'Yes', 'No', 'No',
    'No', 'No', 'Month-to-month', 'Yes',
    'Electronic check', 29.85, 29.85, 'No'
);

-- Cliente de BAJO RIESGO (contrato 2 años, mucho tenure)
INSERT INTO customers (
    customer_id, gender, senior_citizen, partner, dependents,
    tenure, phone_service, multiple_lines, internet_service,
    online_security, online_backup, device_protection, tech_support,
    streaming_tv, streaming_movies, contract, paperless_billing,
    payment_method, monthly_charges, total_charges, churn
) VALUES (
    '5575-GNVDE', 'Male', 0, 'No', 'No',
    34, 'Yes', 'No', 'DSL',
    'Yes', 'No', 'Yes', 'No',
    'No', 'No', 'One year', 'No',
    'Mailed check', 56.95, 1889.50, 'No'
);

-- Cliente de RIESGO MEDIO
INSERT INTO customers (
    customer_id, gender, senior_citizen, partner, dependents,
    tenure, phone_service, multiple_lines, internet_service,
    online_security, online_backup, device_protection, tech_support,
    streaming_tv, streaming_movies, contract, paperless_billing,
    payment_method, monthly_charges, total_charges, churn
) VALUES (
    '3668-QPYBK', 'Male', 0, 'No', 'No',
    2, 'Yes', 'No', 'DSL',
    'Yes', 'Yes', 'No', 'No',
    'No', 'No', 'Month-to-month', 'Yes',
    'Mailed check', 53.85, 108.15, 'Yes'
);

-- Cliente CRÍTICO (senior, mes a mes, alto cargo, ya abandonó)
INSERT INTO customers (
    customer_id, gender, senior_citizen, partner, dependents,
    tenure, phone_service, multiple_lines, internet_service,
    online_security, online_backup, device_protection, tech_support,
    streaming_tv, streaming_movies, contract, paperless_billing,
    payment_method, monthly_charges, total_charges, churn
) VALUES (
    '7795-CFOCW', 'Male', 1, 'No', 'No',
    1, 'Yes', 'No', 'Fiber optic',
    'No', 'No', 'No', 'No',
    'No', 'No', 'Month-to-month', 'Yes',
    'Electronic check', 80.85, 80.85, 'Yes'
);

-- Cliente ESTABLE (contrato 2 años, muchos servicios)
INSERT INTO customers (
    customer_id, gender, senior_citizen, partner, dependents,
    tenure, phone_service, multiple_lines, internet_service,
    online_security, online_backup, device_protection, tech_support,
    streaming_tv, streaming_movies, contract, paperless_billing,
    payment_method, monthly_charges, total_charges, churn
) VALUES (
    '9237-HQITU', 'Female', 0, 'Yes', 'Yes',
    72, 'Yes', 'Yes', 'Fiber optic',
    'Yes', 'Yes', 'Yes', 'Yes',
    'Yes', 'Yes', 'Two year', 'No',
    'Credit card (automatic)', 115.50, 8312.75, 'No'
);

-- ============================================================
-- INSERTAR PREDICCIONES DE EJEMPLO
-- ============================================================

INSERT INTO churn_predictions (
    customer_id, churn_probability, risk_level, will_churn,
    contract, tenure, monthly_charges, prediction_date
) VALUES 
    ('7590-VHVEG', 78.50, 'ALTO', true, 'Month-to-month', 1, 29.85, NOW()),
    ('5575-GNVDE', 15.30, 'BAJO', false, 'One year', 34, 56.95, NOW()),
    ('3668-QPYBK', 45.00, 'MEDIO', false, 'Month-to-month', 2, 53.85, NOW()),
    ('7795-CFOCW', 92.50, 'CRÍTICO', true, 'Month-to-month', 1, 80.85, NOW()),
    ('9237-HQITU', 8.20, 'BAJO', false, 'Two year', 72, 115.50, NOW());

-- ============================================================
-- VERIFICAR DATOS INSERTADOS
-- ============================================================
SELECT 'Clientes insertados:' AS info, COUNT(*) AS total FROM customers;
SELECT 'Predicciones insertadas:' AS info, COUNT(*) AS total FROM churn_predictions;
