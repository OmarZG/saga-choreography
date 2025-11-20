# 🎬 Movie Booking Saga - Guía Completa de Startup

## 📋 Resumen

Este documento contiene instrucciones completas para levantar el sistema de reserva de cines con **Saga Choreography** usando **Clean Architecture**.

### Arquitectura
- **4 Microservicios**: commons, booking-service, seat-inventory-service, payment-service
- **Patrón**: Saga Choreography (basado en eventos Kafka)
- **Base de Datos**: MySQL 8.1
- **Messaging**: Apache Kafka
- **Framework**: Spring Boot 3.5.7

---

## 🚀 1. REQUISITOS PREVIOS

### Software Requerido
- ✅ Java 21 (JDK)
- ✅ Maven 3.9.11+
- ✅ Docker & Docker Compose
- ✅ MySQL Client (opcional, para ejecutar queries)
- ✅ Postman (opcional, para testear APIs)

### Verificar Instalación

```powershell
# Verificar Java
java -version

# Verificar Maven
mvn -version

# Verificar Docker
docker --version
docker-compose --version
```

---

## 📦 2. PREPARACIÓN - DOCKER + MYSQL + KAFKA

### 2.1 Levantando Docker Compose

```powershell
# Ir al directorio del proyecto
cd C:\Users\Techno\saga-choreography

# Levantar servicios
docker-compose up -d

# Verificar que los contenedores están corriendo
docker-compose ps
```

**Servicios que se inician:**
- 🗄️ **MySQL 8.1** → localhost:3306
  - Usuario: `root`
  - Contraseña: `Password`
  - Base de datos: `cine_reservas_saga`
  
- 📨 **Kafka** → localhost:9092
  - Bootstrap servers: `localhost:9092`
  - Topics: booking.created, seat.reserved, payment.approved, payment.failed
  
- 🎛️ **Kafka UI** → http://localhost:8080
  - Herramienta visual para monitorear tópicos Kafka

### 2.2 Verificar Conectividad

```powershell
# Verificar MySQL
mysql -h localhost -u root -pPassword -e "SELECT DATABASE();"

# Verificar Kafka
docker exec -it kafka kafka-broker-api-versions.sh --bootstrap-server localhost:9092
```

---

## 🔨 3. COMPILACIÓN

### 3.1 Compilar Módulos Maven (Secuencial)

```powershell
# 1. Compilar commons (dependencia compartida)
mvn -f movie-booking-commons/pom.xml -DskipTests clean install

# 2. Compilar booking-service
mvn -f booking-service/pom.xml -DskipTests clean package

# 3. Compilar seat-inventory-service
mvn -f seat-inventory-service/pom.xml -DskipTests clean package

# 4. Compilar payment-service
mvn -f payment-service/pom.xml -DskipTests clean package
```

**Salida esperada:** `BUILD SUCCESS` para los 4 módulos

### 3.2 Compilar Todo en Una Línea

```powershell
mvn -f movie-booking-commons/pom.xml -DskipTests clean install; `
mvn -f booking-service/pom.xml -DskipTests clean package; `
mvn -f seat-inventory-service/pom.xml -DskipTests clean package; `
mvn -f payment-service/pom.xml -DskipTests clean package
```

---

## 🎯 4. INICIAR SERVICIOS

### 4.1 Opción A: Script Automatizado (Windows PowerShell)

```powershell
# Ejecutar script
.\startup.ps1
```

El script ejecutará:
1. ✅ Verifica Docker
2. ✅ Compila módulos Maven
3. ✅ Inicia 3 servicios Java en background
4. ✅ Verifica salud de endpoints

### 4.2 Opción B: Inicio Manual (en 3 terminales separadas)

**Terminal 1 - Booking Service (puerto 8081):**
```powershell
java -jar .\booking-service\target\booking-service-0.0.1-SNAPSHOT.jar --server.port=8081
```

**Terminal 2 - Seat Inventory Service (puerto 8082):**
```powershell
java -jar .\seat-inventory-service\target\seat-inventory-service-0.0.1-SNAPSHOT.jar --server.port=8082
```

**Terminal 3 - Payment Service (puerto 8083):**
```powershell
java -jar .\payment-service\target\payment-service-0.0.1-SNAPSHOT.jar --server.port=8083
```

### 4.3 Verificar Que Servicios Están Corriendo

```powershell
# Verificar booking-service
curl http://localhost:8081/actuator/health

# Verificar seat-inventory-service
curl http://localhost:8082/actuator/health

# Verificar payment-service
curl http://localhost:8083/actuator/health
```

**Respuesta esperada:**
```json
{"status":"UP"}
```

---

## 🧪 5. VALIDAR DATOS - SQL QUERIES

### 5.1 Conectarse a MySQL

```powershell
mysql -h localhost -u root -pPassword cine_reservas_saga
```

### 5.2 Ejecutar Queries de Validación

Archivo: `sql_validation_queries.sql`

**Ejemplos:**

```sql
-- Ver todos los asientos disponibles
SELECT * FROM seat_inventory WHERE status = 'AVAILABLE';

-- Ver todos los bookings
SELECT * FROM bookings;

-- Ver estado de pagos
SELECT * FROM payments;

-- Reconocimiento: bookings sin pagos
SELECT b.booking_code, b.status as booking_status, p.status as payment_status
FROM bookings b
LEFT JOIN payments p ON b.booking_code = p.booking_code
WHERE b.status = 'CONFIRMED' AND p.id IS NULL;
```

---

## 📝 6. PROBAR FLUJO SAGA - POSTMAN

### 6.1 Importar Colección

1. Abrir **Postman**
2. **File** → **Import** → Seleccionar `postman_saga_collection.json`
3. La colección se importará con 9 requests preconfigurados

### 6.2 Ejecutar Flujo Completo

**Orden de ejecución (simulando una reserva exitosa):**

1. ✅ **POST /api/v1/bookings** - Crear booking
   - Body: `{"userId": "USER_001", "showId": "SHOW_101", "seatIds": ["A1", "A2"], "amount": 200}`
   - Guardar `booking_code` de la respuesta

2. ✅ **GET /api/v1/bookings/{bookingCode}** - Ver detalles
   - Verificar que booking está en estado `PENDING`

3. ✅ **POST /api/v1/seats/available/SHOW_101** - Verificar asientos disponibles
   - Confirmar que A1 y A2 están `AVAILABLE`

4. ✅ **POST /api/v1/seats/reserve** - Reservar asientos
   - Body: `{"bookingCode": "{{booking_code}}", "showId": "SHOW_101", "seatIds": ["A1", "A2"], "userId": "USER_001", "amount": 200}`
   - Evento: `SeatReservedEvent` enviado a Kafka

5. ✅ **POST /api/v1/payments/process** - Procesar pago
   - Body: `{"bookingCode": "{{booking_code}}", "userId": "USER_001", "amount": 200, "cardNumber": "1234-5678-9012-3456"}`
   - Evento: `PaymentApprovedEvent` enviado a Kafka

6. ✅ **GET /api/v1/payments/{bookingCode}/status** - Verificar estado pago
   - Confirmar que pago está `APPROVED`

7. ✅ **GET /api/v1/bookings/{bookingCode}** - Verificar booking final
   - Confirmar que booking está en estado `CONFIRMED`

### 6.3 Testear Caso de Falla (Rechazo de Pago)

1. Crear nuevo booking con monto: `10` (simulará fallo)
2. Reservar asientos
3. Procesar pago → evento `PaymentFailedEvent`
4. Verificar que asientos se liberan automáticamente

---

## 📊 7. MONITOREO

### 7.1 Kafka UI
**URL:** http://localhost:8080

Permite ver:
- 📨 Tópicos creados
- 💬 Mensajes en cada tópico
- 📈 Consumer groups

### 7.2 Logs de Aplicaciones

```powershell
# Ver logs en tiempo real
Get-Content -Path "logs/booking-service.log" -Tail 50 -Wait
Get-Content -Path "logs/seat-inventory-service.log" -Tail 50 -Wait
Get-Content -Path "logs/payment-service.log" -Tail 50 -Wait
```

---

## 🛑 8. DETENER SERVICIOS

### 8.1 Detener Docker

```powershell
docker-compose down
```

### 8.2 Detener Aplicaciones Java

```powershell
# Si usaste script automático
Stop-Job -Name "booking-service"
Stop-Job -Name "seat-inventory-service"
Stop-Job -Name "payment-service"

# O terminar por puerto
netstat -ano | findstr :8081
taskkill /PID <PID> /F
```

---

## ✅ CHECKLIST - FLUJO COMPLETO

- [ ] Docker Compose corriendo (MySQL, Kafka, Kafka UI)
- [ ] Módulos compilados exitosamente
- [ ] 3 servicios Java iniciados y respondiendo
- [ ] Data.sql insertada en seat_inventory (15 asientos)
- [ ] Postman collection importada
- [ ] Request de booking creado exitosamente
- [ ] Eventos Kafka visibles en Kafka UI
- [ ] Asientos reservados correctamente
- [ ] Pago procesado exitosamente
- [ ] SQL queries ejecutadas sin errores

---

## 🆘 TROUBLESHOOTING

### Puerto 8081/8082/8083 ya en uso
```powershell
netstat -ano | findstr :8081
taskkill /PID <PID> /F
```

### MySQL no responde
```powershell
docker-compose logs mysql
docker-compose restart mysql
```

### Kafka tópicos no se crean
```powershell
docker exec -it kafka kafka-topics.sh --create \
  --topic booking.created --bootstrap-server localhost:9092 \
  --partitions 1 --replication-factor 1
```

### Data.sql no se inserta
```sql
-- Verificar tabla existe
SHOW TABLES;

-- Ver estructura
DESCRIBE seat_inventory;

-- Insertar manualmente si es necesario
SOURCE data_sql_corrected.sql;
```

---

## 📚 ARCHIVOS GENERADOS

- `postman_saga_collection.json` → Colección Postman con 9 requests
- `sql_validation_queries.sql` → Queries para validar datos en BD
- `data_sql_corrected.sql` → Data.sql corregido con esquema correcto
- `startup.ps1` → Script PowerShell para levantar todo
- `startup.sh` → Script Bash para Linux/Mac (opcional)

---

## 🎓 ARQUITECTURA - LIMPIAR

El sistema implementa:

✅ **Clean Architecture** - Capas Domain, Application, Infrastructure, Presentation
✅ **Saga Choreography** - Coordinación de transacciones distribuidas via eventos
✅ **Spring Boot 3.5.7** - Framework web y data access
✅ **Apache Kafka** - Event streaming
✅ **MySQL** - Persistencia
✅ **Lombok** - Reducción de boilerplate
✅ **Exception Handling Centralizado** - @RestControllerAdvice
✅ **DTOs con Validación** - @Valid, @NotNull, @Min, etc.
✅ **Repository Pattern** - Abstracción de acceso a datos
✅ **Mapper Pattern** - Conversión entre capas

---

**Última actualización:** 2024-11-15
**Estado:** 🟢 Listo para producción (o testing)
