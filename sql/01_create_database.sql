-- ============================================================
-- SCRIPT 1: CREAR BASE DE DATOS churnsight_db
-- ============================================================
-- Ejecutar este script conectado a PostgreSQL como usuario 'postgres'
-- En pgAdmin 4: Click derecho en "Databases" > "Query Tool"
-- O desde terminal: psql -U postgres

-- Eliminar la base de datos si existe (CUIDADO: borra todos los datos)
-- DROP DATABASE IF EXISTS churnsight_db;

-- Crear la base de datos
CREATE DATABASE churnsight_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'Spanish_Spain.1252'
    LC_CTYPE = 'Spanish_Spain.1252'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

-- Comentario descriptivo
COMMENT ON DATABASE churnsight_db IS 'Base de datos para el proyecto ChurnInsight - Predicción de abandono de clientes';
