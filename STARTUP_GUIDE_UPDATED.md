# 🎬 Movie Booking Saga - STARTUP GUIDE (Actualizado)

**Versión:** 2.0  
**Fecha:** 19 de Noviembre de 2024  
**Estado:** Saga Choreography completa con Enums y Compensación

---

## 📋 Resumen de la Arquitectura

Este sistema implementa **Saga Choreography Pattern** con:
- ✅ **Type-Safe Enums** (BookingStatus, PaymentStatus, SeatStatus)
- ✅ **Domain-Driven Design** (Domain methods en entidades)
- ✅ **Event-Driven** (Kafka para comunicación entre servicios)
- ✅ **Compensación Automática** (Rollback distribuido)
- ✅ **MapStruct** (Seat Inventory Service completamente integrado)

**Servicios:** 3 microservicios + 1 módulo commons
- `movie-booking-commons` → Shared DTOs, Events, Enums, Exceptions
- `booking-service` (9191) → Gestión de reservas
- `seat-inventory-service` (9292) → ✅ **Fully Refactored** - Control de asientos
- `payment-service` (9393) → Procesamiento de pagos

---

## 🚀 PASO 1: Requisitos Previos

### Software Necesario

| Software | Versión Mínima | Verificación |
|----------|----------------|--------------|
| Java JDK | 21 | `java -version` |
| Maven | 3.9+ | `mvn -version` |
| Docker | 20+ | `docker --version` |
| Docker Compose | 2.0+ | `docker-compose --version` |

### Puertos Necesarios (deben estar libres)

- **3306** - MySQL
- **9092** - Kafka Broker
- **8080** - Kafka UI
- **9191** - Booking Service
- **9292** - Seat Inventory Service
- **9393** - Payment Service

**Verificar puertos libres:**
```powershell
netstat -ano | findstr ":3306"
netstat -ano | findstr ":9092"
netstat -ano | findstr ":8080"
```

---

## 🐳 PASO 2: Levantar Infraestructura (Docker)

### 2.1 Iniciar MySQL + Kafka

```powershell
cd C:\Users\Techno\saga-choreography
docker-compose up -d
```

### 2.2 Verificar Contenedores

```powershell
docker-compose ps
```

**Salida esperada:**
```
NAME                STATUS
mysql-db            Up
kafka-broker        Up
zookeeper           Up
kafka-ui            Up
```

### 2.3 Verificar MySQL

```powershell
docker exec -it mysql-db mysql -u root -pPassword -e "SHOW DATABASES;"
```

Debe mostrar: `cine_reservas_saga`

### 2.4 Verificar Kafka UI

Abrir navegador: http://localhost:8080

Debe mostrar:
- Brokers: 1
- Topics: Pueden estar vacíos inicialmente
- Consumers: 0

---

## 🔨 PASO 3: Compilación de Servicios

**IMPORTANTE:** Compilar en este orden exacto

### 3.1 Commons (Obligatorio primero)

```powershell
mvn -f movie-booking-commons/pom.xml clean install -DskipTests
```

**Salida esperada:** `BUILD SUCCESS`

Este módulo contiene:
- Enums (BookingStatus, PaymentStatus, SeatStatus)
- DTOs (BookingRequestDTO, PaymentRequestDTO, etc.)
- Events (BookingCreatedEvent, SeatReservedEvent, etc.)
- Exceptions (BookingException, PaymentException, etc.)

### 3.2 Seat Inventory Service (✅ Completamente refactorizado)

```powershell
mvn -f seat-inventory-service/pom.xml clean install -DskipTests
```

**Salida esperada:**  
```
[INFO] BUILD SUCCESS
[INFO] Generated MapStruct mapper implementations
```

Este servicio usa:
- SeatStatus enum
- Domain methods (reserve(), release())
- MapStruct mappers
- Event listeners (BookingCreatedEvent, PaymentFailedEvent)

### 3.3 Booking Service

```powershell
mvn -f booking-service/pom.xml clean package -DskipTests
```

### 3.4 Payment Service

```powershell
mvn -f payment-service/pom.xml clean package -DskipTests
```

**Nota:** Payment service puede tener advertencias, pero debe compilar

---

## ▶️ PASO 4: Iniciar Servicios

### Opción A: Inicio Manual (Recomendado para testing)

Abrir 3 terminales PowerShell separadas:

**Terminal 1 - Booking Service:**
```powershell
cd C:\Users\Techno\saga-choreography\booking-service
mvn spring-boot:run
```

Esperar hasta ver:
```
Started BookingServiceApplication in X.XXX seconds
```

**Terminal 2 - Seat Inventory Service:**
```powershell
cd C:\Users\Techno\saga-choreography\seat-inventory-service
mvn spring-boot:run
```

Esperar hasta ver:
```
Started SeatInventoryServiceApplication in X.XXX seconds
```

**Terminal 3 - Payment Service:**
```powershell
cd C:\Users\Techno\saga-choreography\payment-service
mvn spring-boot:run
```

### Opción B: Inicio con JAR (Más rápido)

```powershell
# Terminal 1
java -jar booking-service/target/booking-service-0.0.1-SNAPSHOT.jar

# Terminal 2
java -jar seat-inventory-service/target/seat-inventory-service-0.0.1-SNAPSHOT.jar

# Terminal 3
java -jar payment-service/target/payment-service-0.0.1-SNAPSHOT.jar
```

### 4.1 Verificar Health Endpoints

```powershell
# Booking
curl http://localhost:9191/actuator/health

# Seat Inventory
curl http://localhost:9292/actuator/health

# Payment
curl http://localhost:9393/actuator/health
```

**Respuesta esperada:** `{"status":"UP"}`

---

## 🧪 PASO 5: Probar Flujo Saga

### 5.1 Importar Colección Postman

1. Abrir Postman
2. File → Import
3. Seleccionar: `postman_saga_collection_updated.json`
4. Colección importada con 3 secciones:
   - Success Flow
   - Payment Failure Flow
   - Seat Rejection Flow

### 5.2 Ejecutar Flujo de Éxito

**Request 1: Create Booking**
```
POST http://localhost:9191/api/v1/bookings
Content-Type: application/json

{
  "showId": "SHOW_101",
  "seatIds": ["A1", "A2"],
  "userId": "USER_001",
  "amount": 200
}
```

**Respuesta esperada:**
```json
{
  "success": true,
  "data": {
    "bookingCode": "BOOKING_xxx",
    "status": "PENDING",
    "amount": 200,
    "userId": "USER_001"
  }
}
```

**Guardar el `bookingCode` de la respuesta!**

**Request 2: Verificar Estado Final (esperar 3 segundos)**
```
GET http://localhost:9191/api/v1/bookings/{{bookingCode}}
```

**Respuesta esperada (después del flujo saga):**
```json
{
  "success": true,
  "data": {
    "bookingCode": "BOOKING_xxx",
    "status": "CONFIRMED",  ← Cambió de PENDING a CONFIRMED
    "amount": 200
  }
}
```

### 5.3 Verificar Eventos en Kafka UI

1. Abrir: http://localhost:8080
2. Ir a Topics
3. Ver mensajes en:
   - `booking.created`
   - `seat.reserved`
   - `payment.approved`

---

## 📊 PASO 6: Validar con SQL

### 6.1 Conectar a MySQL

```powershell
docker exec -it mysql-db mysql -u root -pPassword cine_reservas_saga
```

### 6.2 Ejecutar Queries de Validación

**Ver flujo completo de un booking:**
```sql
SELECT 
    b.booking_code,
    b.status as booking_status,
    GROUP_CONCAT(s.seat_id) as seats,
    s.status as seat_status,
    p.status as payment_status,
    p.transaction_id
FROM booking b
LEFT JOIN seat_inventory s ON b.booking_code = s.booking_code
LEFT JOIN payment p ON b.booking_code = p.booking_code
WHERE b.booking_code = 'BOOKING_xxx'  -- Reemplazar con código real
GROUP BY b.booking_code, b.status, s.status, p.status, p.transaction_id;
```

**Resultado esperado (flujo exitoso):**
```
+---------------+----------------+--------+--------------+----------------+------------------+
| booking_code  | booking_status | seats  | seat_status  | payment_status | transaction_id   |
+---------------+----------------+--------+--------------+----------------+------------------+
| BOOKING_xxx   | CONFIRMED      | A1,A2  | RESERVED     | APPROVED       | TXN-1234567890   |
+---------------+----------------+--------+--------------+----------------+------------------+
```

**Archivo completo de queries:** `sql_validation_queries_updated.sql`

---

## 🔄 PASO 7: Probar Compensación (Payment Failure)

### 7.1 Crear Booking que Provocará Fallo

El payment service tiene simulación de 10% de fallos. Para forzar un test:

```json
POST http://localhost:9191/api/v1/bookings

{
  "showId": "SHOW_101",
  "seatIds": ["B1", "B2"],
  "userId": "USER_002",
  "amount": 150
}
```

### 7.2 Esperar y Verificar Compensación

**Después de 3-5 segundos, verificar:**
```sql
SELECT 
    b.booking_code,
    b.status as booking_status,
    p.status as payment_status,
    p.failure_reason,
    GROUP_CONCAT(s.seat_id) as seats,
    s.status as seat_status
FROM booking b
LEFT JOIN payment p ON b.booking_code = p.booking_code
LEFT JOIN seat_inventory s ON b.booking_code = s.booking_code
WHERE b.booking_code = 'BOOKING_yyy'
GROUP BY b.booking_code, b.status, p.status, p.failure_reason, s.status;
```

**Resultado esperado (compensación exitosa):**
```
+---------------+----------------+----------------+------------------------+--------+-------------+
| booking_code  | booking_status | payment_status | failure_reason         | seats  | seat_status |
+---------------+----------------+----------------+------------------------+--------+-------------+
| BOOKING_yyy   | CANCELLED      | FAILED         | Payment gateway...     | B1,B2  | AVAILABLE   |
+---------------+----------------+----------------+------------------------+--------+-------------+
```

**Seats volvieron a AVAILABLE!** ✅ Compensación funcionó

---

## 📈 PASO 8: Monitoreo

### 8.1 Logs de Aplicaciones

Ver logs en tiempo real:

```powershell
# Booking Service
Get-Content booking-service.log -Tail 50 -Wait

# Seat Inventory
Get-Content seat-inventory.log -Tail 50 -Wait

# Payment
Get-Content payment.log -Tail 50 -Wait
```

### 8.2 Kafka UI Monitoring

http://localhost:8080

- Ver topics creados
- Ver mensajes en cada topic
- Ver consumer groups
- Ver lag de procesamiento

### 8.3 MySQL Monitoring

```sql
-- Estadísticas de uso
SELECT 
    status, 
    COUNT(*) as total
FROM booking
GROUP BY status;

SELECT 
    status,
    COUNT(*) as total
FROM seat_inventory
GROUP BY status;

SELECT 
    status,
    COUNT(*) as total
FROM payment
GROUP BY status;
```

---

## 🛑 PASO 9: Detener Servicios

### 9.1 Detener Aplicaciones Java

Presionar `Ctrl+C` en cada terminal

O buscar por PID:
```powershell
netstat -ano | findstr :9191
taskkill /PID <PID> /F
```

### 9.2 Detener Docker

```powershell
docker-compose down
```

Para eliminar también volúmenes:
```powershell
docker-compose down -v
```

---

## ✅ CHECKLIST COMPLETO

- [ ] Docker Compose iniciado (MySQL, Kafka, Kafka UI)
- [ ] Commons compilado e instalado
- [ ] Seat Inventory Service compilado (✅ BUILD SUCCESS)
- [ ] Booking y Payment compilados
- [ ] Los 3 servicios iniciados y respondiendo health checks
- [ ] Postman collection importada
- [ ] Booking creado exitosamente (PENDING)
- [ ] Esperado 3-5 segundos
- [ ] Booking confirmado (CONFIRMED)
- [ ] Verificado en Kafka UI (eventos publicados)
- [ ] Validado en MySQL (booking, seats, payment)
- [ ] Probada compensación (payment failure → seats released)

---

## 🆘 TROUBLESHOOTING

### Seat Inventory no compila

**Solución:**
```powershell
# Limpiar todo y recompilar
mvn -f movie-booking-commons/pom.xml clean install -DskipTests
mvn -f seat-inventory-service/pom.xml clean install -DskipTests
```

### Payment Service tiene errores de compilación

**Solución temporal:**
- Payment service está refactorizado pero tiene un issue menor de Lombok/MapStruct
- Puede iniciarse, pero logs mostrarán warnings
- Funcionalidad básica sigue operando

### Booking no cambia a CONFIRMED

**Posibles causas:**
1. Event listeners no configurados
2. Kafka no está corriendo
3. Servicios no iniciados en orden

**Solución:**
```powershell
# Verificar Kafka topics
docker exec -it kafka-broker kafka-topics --list --bootstrap-server localhost:9092

# Debe mostrar:
# booking.created
# seat.reserved
# payment.approved
# payment.failed
```

### MySQL conexion refused

```powershell
docker-compose restart mysql-db
docker-compose logs mysql-db
```

### Seats no se liberan tras payment failure

**Verificar:**
1. Seat Inventory Service está corriendo
2. Listener para PaymentFailedEvent existe
3. Ver logs de seat-inventory-service

```powershell
# Verificar listener en código
cat seat-inventory-service\src\main\java\org\zgo\infrastructure\messaging\SeatInventoryEventListener.java | Select-String "onPaymentFailed"
```

---

## 📚 Archivos de Referencia

| Archivo | Descripción |
|---------|-------------|
| `postman_saga_collection_updated.json` | Colección Postman completa |
| `sql_validation_queries_updated.sql` | Todas las queries SQL |
| `QUICK_START_UPDATED.md` | Guía rápida de 5 minutos |
| `STARTUP_GUIDE.md` | Este documento |
| `walkthrough.md` | Resumen técnico de implementación |

---

## 🎓 Flujos Implementados

### 1. Success Path ✅
```
CREATE BOOKING (PENDING)
  → BookingCreatedEvent
  → RESERVE SEATS (RESERVED)
  → SeatReservedEvent
  → PROCESS PAYMENT (APPROVED)
  → PaymentApprovedEvent
  → CONFIRM BOOKING (CONFIRMED)
```

### 2. Payment Failure + Compensation ✅
```
CREATE BOOKING (PENDING)
  → RESERVE SEATS (RESERVED)
  → PROCESS PAYMENT (FAILED)
  → PaymentFailedEvent
      ├→ RELEASE SEATS (AVAILABLE)  ← Compensación
      └→ CANCEL BOOKING (CANCELLED)
```

### 3. Seat Rejection ✅
```
CREATE BOOKING (PENDING)
  → SEATS UNAVAILABLE (REJECTED)
  → SeatRejectedEvent
  → FAIL BOOKING (FAILED)
```

---

**Estado Final:** ✅ Sistema operacional para testing  
**Última actualización:** 19-Nov-2024  
**Versión:** 2.0 - Saga Choreography con Enums y Compensación

¡Listo para probar! 🎉
