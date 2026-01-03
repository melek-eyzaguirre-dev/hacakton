# 🐘 Guía de Configuración PostgreSQL + pgAdmin 4 para ChurnSight

## 📋 Prerequisitos
- PostgreSQL v18 instalado
- pgAdmin 4 instalado
- El servicio de PostgreSQL debe estar corriendo

---

## 🔧 PASO 1: Verificar que PostgreSQL está corriendo

### Desde PowerShell (como Administrador):
```powershell
# Ver el estado del servicio
Get-Service -Name "postgresql*"

# Si no está corriendo, iniciarlo
Start-Service -Name "postgresql-x64-18"
```

### O desde CMD:
```cmd
net start postgresql-x64-18
```

---

## 🖥️ PASO 2: Abrir pgAdmin 4 y Conectar al Servidor

1. **Abrir pgAdmin 4** desde el menú de inicio
2. En el panel izquierdo, expandir **"Servers"**
3. Si no hay servidor configurado:
   - Click derecho en "Servers" → **"Register" → "Server..."**
   - **General tab:**
     - Name: `PostgreSQL 18`
   - **Connection tab:**
     - Host: `localhost`
     - Port: `5432`
     - Username: `postgres`
     - Password: *tu contraseña de postgres*
     - ✅ Save password
   - Click **"Save"**

---

## 🗄️ PASO 3: Crear la Base de Datos churnsight_db

### Opción A: Usando la interfaz de pgAdmin 4
1. Expandir tu servidor **PostgreSQL 18**
2. Click derecho en **"Databases"**
3. Seleccionar **"Create" → "Database..."**
4. En el formulario:
   - **Database:** `churnsight_db`
   - **Owner:** `postgres`
   - **Encoding:** `UTF8`
5. Click **"Save"**

### Opción B: Usando Query Tool
1. Click derecho en **PostgreSQL 18** → **"Query Tool"**
2. Pegar y ejecutar este SQL:

```sql
CREATE DATABASE churnsight_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    CONNECTION LIMIT = -1;
```

3. Presionar **F5** o click en ▶️ para ejecutar

---

## 📊 PASO 4: Crear las Tablas

1. En pgAdmin, expandir **churnsight_db**
2. Click derecho en **churnsight_db** → **"Query Tool"**
3. Copiar y pegar el contenido del archivo `sql/02_create_tables.sql`
4. Ejecutar con **F5**

---

## 📝 PASO 5: Insertar Datos de Prueba

1. En el mismo Query Tool de churnsight_db
2. Copiar y pegar el contenido del archivo `sql/03_insert_test_data.sql`
3. Ejecutar con **F5**

---

## ✅ PASO 6: Verificar la Instalación

En Query Tool, ejecutar:

```sql
-- Verificar tablas creadas
SELECT table_name 
FROM information_schema.tables 
WHERE table_schema = 'public';

-- Contar registros
SELECT 'customers' as tabla, COUNT(*) as registros FROM customers
UNION ALL
SELECT 'churn_predictions', COUNT(*) FROM churn_predictions;

-- Ver algunos clientes
SELECT customer_id, gender, tenure, contract, monthly_charges, churn 
FROM customers 
LIMIT 5;
```

---

## 🔐 PASO 7: Configurar application.properties

Editar el archivo `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/churnsight_db
spring.datasource.username=postgres
spring.datasource.password=TU_PASSWORD_REAL_AQUI
```

⚠️ **IMPORTANTE:** Reemplaza `TU_PASSWORD_REAL_AQUI` con tu contraseña de PostgreSQL.

---

## 🚀 PASO 8: Ejecutar la Aplicación

Desde PowerShell en la carpeta del proyecto:

```powershell
.\mvnw.cmd spring-boot:run
```

Deberías ver en el log:
```
HikariPool-1 - Start completed.
Started ChurnsightApplication in X.XXX seconds
```

---

## 🧪 PASO 9: Probar con Postman

### Endpoint: Obtener todos los clientes
- **GET** `http://localhost:8080/api/v1/customers`

### Endpoint: Obtener cliente por ID
- **GET** `http://localhost:8080/api/v1/customers/7590-VHVEG`

### Endpoint: Predecir churn
- **POST** `http://localhost:8080/api/v1/predict`
- **Body (JSON):**
```json
{
  "customerId": "7590-VHVEG",
  "tenure": 1,
  "contract": "Month-to-month",
  "monthlyCharges": 29.85,
  "totalCharges": 29.85,
  "internetService": "DSL",
  "onlineSecurity": "No",
  "techSupport": "No",
  "paymentMethod": "Electronic check"
}
```

---

## 🔍 Ver Datos en pgAdmin 4

### Para ver los datos de una tabla:
1. Expandir **churnsight_db** → **Schemas** → **public** → **Tables**
2. Click derecho en la tabla (ej: `customers`)
3. Seleccionar **"View/Edit Data"** → **"All Rows"**

### Para ejecutar consultas personalizadas:
1. Click derecho en **churnsight_db** → **"Query Tool"**
2. Escribir tu consulta SQL
3. Presionar **F5**

---

## 🛠️ Solución de Problemas Comunes

### Error: "password authentication failed"
- Verificar que la contraseña en `application.properties` sea correcta
- Probar la conexión primero en pgAdmin 4

### Error: "database churnsight_db does not exist"
- Ejecutar el script `sql/01_create_database.sql` en pgAdmin

### Error: "Connection refused"
- Verificar que PostgreSQL esté corriendo: `Get-Service postgresql*`
- Verificar que el puerto 5432 esté libre

### Error: "relation customers does not exist"
- Ejecutar el script `sql/02_create_tables.sql`

---

## 📁 Estructura de Archivos SQL

```
sql/
├── 01_create_database.sql    # Crear la BD (ejecutar primero)
├── 02_create_tables.sql      # Crear tablas customers y churn_predictions
├── 03_insert_test_data.sql   # Datos de prueba (5 clientes)
└── 04_useful_queries.sql     # Consultas útiles para explorar datos
```

---

## 🎯 Resumen de Comandos Rápidos

```powershell
# 1. Crear BD desde terminal (alternativa a pgAdmin)
psql -U postgres -c "CREATE DATABASE churnsight_db;"

# 2. Ejecutar scripts SQL
psql -U postgres -d churnsight_db -f sql/02_create_tables.sql
psql -U postgres -d churnsight_db -f sql/03_insert_test_data.sql

# 3. Iniciar Spring Boot
.\mvnw.cmd spring-boot:run

# 4. Probar API (desde otra terminal)
curl http://localhost:8080/api/v1/customers
```
