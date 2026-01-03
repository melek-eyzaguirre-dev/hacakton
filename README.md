# 🎯 ChurnSight API - Sistema de Predicción de Abandono de Clientes

<p align="center">
  <img src="https://img.shields.io/badge/Spring%20Boot-4.0.1-brightgreen?style=for-the-badge&logo=springboot" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Java-17+-orange?style=for-the-badge&logo=openjdk" alt="Java">
  <img src="https://img.shields.io/badge/PostgreSQL-18-blue?style=for-the-badge&logo=postgresql" alt="PostgreSQL">
  <img src="https://img.shields.io/badge/Hackathon-Alura%202025-purple?style=for-the-badge" alt="Hackathon">
</p>

## 📋 Descripción

**ChurnSight** es una API REST que predice la probabilidad de que un cliente cancele su servicio de telecomunicaciones (churn). El sistema analiza múltiples factores como tipo de contrato, antigüedad, servicios contratados y método de pago para generar predicciones precisas.

### 🎯 Objetivos del Hackathon Cumplidos
- ✅ **Clasificación binaria:** "Va a cancelar" / "Va a continuar"
- ✅ **Endpoint de predicción** que recibe datos y devuelve la predicción
- ✅ **Persistencia** en base de datos PostgreSQL
- ✅ **API REST funcional** con Spring Boot

---

## 🚀 Inicio Rápido (5 minutos)

### Prerequisitos
- ☕ **Java 17** o superior
- 🐘 **PostgreSQL 15+** (recomendado v18)
- 📦 **Maven 3.8+** (incluido con Maven Wrapper)
- 🔧 **Git**

---

### 1️⃣ Clonar el Repositorio
```bash
git clone https://github.com/melek-eyzaguirre-dev/hacakton.git
cd hacakton
git checkout hackaton-alura25
```

### 2️⃣ Crear Base de Datos PostgreSQL

#### Opción A: Usando pgAdmin 4
1. Abrir pgAdmin 4
2. Click derecho en **Databases** → **Create** → **Database**
3. Nombre: `churnsight_db`
4. Click **Save**

#### Opción B: Usando Terminal
```bash
psql -U postgres -c "CREATE DATABASE churnsight_db;"
```

### 3️⃣ Configurar Credenciales

Editar `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/churnsight_db
spring.datasource.username=postgres
spring.datasource.password=TU_PASSWORD_AQUI
```

> ⚠️ **Sin contraseña?** Dejar vacío: `spring.datasource.password=`

### 4️⃣ Ejecutar la Aplicación

#### Windows (PowerShell)
```powershell
.\mvnw.cmd spring-boot:run
```

#### Linux/Mac
```bash
./mvnw spring-boot:run
```

### 5️⃣ Verificar que Funciona

Abrir: **http://localhost:8080/api/v1/status**

```json
{
  "success": true,
  "message": "ChurnInsight API funcionando correctamente",
  "version": "1.0"
}
```

🎉 **¡Listo! La API está funcionando.**

---

## 📡 Endpoints de la API

### Base URL: `http://localhost:8080/api/v1`

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/status` | Estado de la API |
| `POST` | `/predict` | ⭐ **Predecir churn de un cliente** |
| `GET` | `/predict/prioritized` | Clientes priorizados por riesgo |
| `GET` | `/predict/dashboard` | Métricas y estadísticas |
| `GET` | `/customers` | Listar todos los clientes |

---

## 🔮 Cómo Hacer una Predicción

### Endpoint Principal
```
POST http://localhost:8080/api/v1/predict
Content-Type: application/json
```

### Ejemplo: Cliente de ALTO RIESGO
```json
{
    "customerID": "TEST-001",
    "gender": "Male",
    "seniorCitizen": 1,
    "partner": "No",
    "dependents": "No",
    "tenure": 2,
    "phoneService": "Yes",
    "multipleLines": "No",
    "internetService": "Fiber optic",
    "onlineSecurity": "No",
    "onlineBackup": "No",
    "deviceProtection": "No",
    "techSupport": "No",
    "streamingTV": "No",
    "streamingMovies": "No",
    "contract": "Month-to-month",
    "paperlessBilling": "Yes",
    "paymentMethod": "Electronic check",
    "monthlyCharges": 85.50,
    "totalCharges": 171.00
}
```

### Respuesta del Hackathon
```json
{
    "prevision": "Va a cancelar",
    "probabilidad": 0.81,
    "customerId": "TEST-001",
    "nivelRiesgo": "ALTO",
    "recomendaciones": [
        "Ofrecer descuento del 20% por cambio a contrato anual",
        "Contacto proactivo del equipo de retención"
    ],
    "success": true
}
```

---

## 🧪 JSONs de Prueba Listos

### 📁 Ubicación: `test-data/`

| Archivo | Descripción | Resultado Esperado |
|---------|-------------|-------------------|
| `high-risk-customer.json` | Cliente nuevo, mes a mes, sin servicios | "Va a cancelar" (~80%) |
| `medium-risk-customer.json` | Cliente 1 año, algunos servicios | "Va a continuar" (~45%) |
| `low-risk-customer.json` | Cliente antiguo, contrato 2 años | "Va a continuar" (~15%) |

### Cómo usar en Postman:
1. Abrir Postman
2. `POST` → `http://localhost:8080/api/v1/predict`
3. Body → raw → JSON
4. Copiar contenido del archivo JSON
5. Send

---

## 📁 Estructura del Proyecto

```
churnsight-backend/
├── 📂 src/main/java/com/churnsight/
│   ├── ChurnsightApplication.java      # Clase principal
│   ├── 📂 controller/                   # Endpoints REST
│   │   ├── PredictController.java      # ⭐ /predict
│   │   └── ChurnController.java        # /customers
│   ├── 📂 dto/                          # Objetos de transferencia
│   │   ├── ChurnPredictionRequest.java
│   │   └── ChurnPredictionResponse.java
│   ├── 📂 model/                        # Entidades JPA
│   │   ├── Customer.java
│   │   └── ChurnPrediction.java
│   ├── 📂 service/                      # Lógica de negocio
│   │   └── ChurnPredictionService.java # ⭐ Algoritmo de predicción
│   └── 📂 repository/                   # Acceso a datos
├── 📂 src/main/resources/
│   └── application.properties           # ⚙️ Configuración BD
├── 📂 sql/                              # Scripts SQL
│   ├── 02_create_tables.sql
│   └── 03_insert_test_data.sql
├── 📂 test-data/                        # JSONs de prueba
│   ├── high-risk-customer.json
│   ├── medium-risk-customer.json
│   └── low-risk-customer.json
├── 📂 postman/                          # Colección Postman
│   └── ChurnSight_API_Collection.json
├── pom.xml                              # Dependencias
└── README.md                            # 📖 Este archivo
```

---

## 🗄️ Base de Datos

### Tablas Principales

| Tabla | Descripción |
|-------|-------------|
| `customers` | Clientes importados del dataset |
| `churn_predictions` | Historial de predicciones |

### Cargar datos de prueba (opcional)
```bash
psql -U postgres -d churnsight_db -f sql/03_insert_test_data.sql
```

---

## 🔧 Solución de Problemas

| Error | Solución |
|-------|----------|
| `Port 8080 already in use` | `netstat -ano \| findstr :8080` → `taskkill /PID <PID> /F` |
| `Database does not exist` | `psql -U postgres -c "CREATE DATABASE churnsight_db;"` |
| `Connection refused` | Verificar que PostgreSQL esté corriendo |
| `Password authentication failed` | Verificar contraseña en `application.properties` |
| `mvnw: not found` | En Windows usar `.\mvnw.cmd` en lugar de `./mvnw` |

---

## 🏆 Formato de Respuesta del Hackathon

El endpoint cumple con el formato requerido:

```json
{
    "prevision": "Va a cancelar",
    "probabilidad": 0.81
}
```

Campos adicionales (valor agregado):
- `nivelRiesgo`: CRITICO, ALTO, MEDIO, BAJO
- `recomendaciones`: Lista de acciones sugeridas
- `factoresRelevantes`: Top 3 factores de riesgo

---

## 👥 Equipo - Hackathon Alura 2025

| Rol | Integrante |
|-----|------------|
| Backend | Julieta |
| Data Science | [Nombre] |
| Frontend | [Nombre] |

---

## 📝 Licencia

Proyecto desarrollado para el **Hackathon Alura LATAM 2025**.

---

<p align="center">
  <b>🎯 ChurnSight - Prediciendo el futuro de tus clientes</b><br>
  <i>Hackathon Alura 2025</i>
</p>
