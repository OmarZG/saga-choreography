# 🚀 QUICK START - Movie Booking Saga

**Última Actualización:** 19 de Noviembre de 2024  
**Versión:** 2.0 - Saga Choreography con Enums y Compensación

---

## ✨ ¿Qué Se Implementó?

### Arquitectura Saga Choreography Completa

✅ **Enums Type-Safe**
- `BookingStatus`: PENDING, CONFIRMED, CANCELLED, FAILED
- `PaymentStatus`: PENDING, APPROVED, REJECTED, FAILED, REFUNDED
- `SeatStatus`: AVAILABLE, RESERVED, REJECTED

✅ **Domain-Driven Design**
- Entidades con domain methods (`reserve()`, `approve()`, `confirm()`)
- Factory methods para creación (`createPending()`, `createAvailableSeat()`)
- Validaciones en  el dominio

✅ **Flujo de Eventos Completo**
```
BookingCreatedEvent → SeatReservedEvent/SeatRejectedEvent → 
PaymentApprovedEvent/PaymentFailedEvent → Booking Status Update
```

✅ **Compensación de Transacciones**
- Payment falla → Seats liberados automáticamente
- Seats rechazados → Booking marcado como FAILED
- Event-driven rollback

✅ **MapStruct Integration** (Seat Inventory)
- Mapeo automático DTO ↔ Entity ↔ Events
- Type-safe transformations

---

## 📋 Arquitectura de 3 Servicios

| Servicio | Puerto | Estado | Descripción |
|----------|--------|--------|-------------|
| **booking-service** | 9191 | ✅ Working | Maneja bookings, escucha payment/seat events |
| **seat-inventory-service** | 9292 | ✅ **Fully Refactored** | Reserva/libera asientos, usa SeatStatus enum |
| **payment-service** | 9393 | 🔄 Refactored | Procesa pagos (simulado 90% éxito), usa PaymentStatus enum |

---

## 🎯 3 Flujos Principales

### 1. Flujo Exitoso (Happy Path)

```
USER → CREATE BOOKING (PENDING)
    ↓ BookingCreatedEvent
SEAT INVENTORY → Reserve Seats (RESERVED)
    ↓ SeatReservedEvent
PAYMENT SERVICE → Process Payment (APPROVED)
    ↓ PaymentApprovedEvent
BOOKING SERVICE → Update Status (CONFIRMED) ✅
```

### 2. Flujo de Fallo de Pago + Compensación

```
USER → CREATE BOOKING (PENDING)
    ↓ BookingCreatedEvent
SEAT INVENTORY → Reserve Seats (RESERVED)
    ↓ SeatReservedEvent
PAYMENT SERVICE → Payment Fails (FAILED)
    ↓ PaymentFailedEvent
    ├→ SEAT INVENTORY → Release Seats (AVAILABLE) 🔄 Compensación
    └→ BOOKING SERVICE → Cancel Booking (CANCELLED)
```

### 3. Flujo de Rechazo de Asientos

```
USER → CREATE BOOKING (PENDING)
    ↓ BookingCreatedEvent
SEAT INVENTORY → Seats Unavailable (REJECTED)
    ↓ SeatRejectedEvent
BOOKING SERVICE → Mark as Failed (FAILED)
```

---

## ⚡ Inicio Rápido (5 minutos)

### 1️⃣ Levantar Infraestructura

```powershell
cd C:\Users\Techno\saga-choreography
docker-compose up -d
```

Verifica:
- MySQL: `docker exec -it mysql-db mysql -u root -pPassword`
- Kafka UI: http://localhost:8080

### 2️⃣ Compilar Servicios

```powershell
# Commons (obligatorio primero)
mvn -f movie-booking-commons/pom.xml clean install -DskipTests

# Seat Inventory (fully refactored)
mvn -f seat-inventory-service/pom.xml clean install -DskipTests

# Booking y Payment
mvn -f booking-service/pom.xml clean package -DskipTests
mvn -f payment-service/pom.xml clean package -DskipTests
```

**Seat Inventory** debe compilar con **BUILD SUCCESS** ✅

### 3️⃣ Iniciar Servicios (3 terminales)

**Terminal 1 - Booking:**
```powershell
cd booking-service
mvn spring-boot:run
```

**Terminal 2 - Seat Inventory:**
```powershell
cd seat-inventory-service
mvn spring-boot:run
```

**Terminal 3 - Payment:**
```powershell
cd payment-service
mvn spring-boot:run
```

### 4️⃣ Probar Flujo con Postman

1. Importar: `postman_saga_collection_updated.json`
2. Ejecutar: "Step 1 - Create Booking"
3. Esperar ~2-3 segundos
4. Ejecutar: "Step 3 - Wait and Check Final Status"
5. Verificar status = `CONFIRMED`

---

## 🧪 Validación con SQL

```sql
USE cine_reservas_saga;

-- Ver flujo completo
SELECT 
    b.booking_code,
    b.status as booking_status,
    GROUP_CONCAT(s.seat_id) as seats,
    s.status as seat_status,
    p.status as payment_status
FROM booking b
LEFT JOIN seat_inventory s ON b.booking_code = s.booking_code
LEFT JOIN payment p ON b.booking_code = p.booking_code
GROUP BY b.booking_code, b.status, s.status, p.status
ORDER BY b.created_at DESC;
```

Archivo completo: `sql_validation_queries_updated.sql`

---

## 📊 Verificar Compensación

### Crear booking que causará fallo de pago:

```json
POST http://localhost:9191/api/v1/bookings
{
  "showId": "SHOW_101",
  "seatIds": ["C1", "C2"],
  "userId": "TEST_USER",
  "amount": 100
}
```

### Verificar compensación en MySQL:

```sql
-- Debe mostrar seats en AVAILABLE después de payment failure
SELECT booking_code, seat_id, status 
FROM seat_inventory 
WHERE booking_code = 'BOOKING_xxx';  -- Reemplazar con código real

-- Debe mostrar payment FAILED y booking CANCELLED
SELECT b.status, p.status 
FROM booking b 
JOIN payment p ON b.booking_code = p.booking_code 
WHERE b.booking_code = 'BOOKING_xxx';
```

---

## 🎓 Patrones Implementados

### Domain-Driven Design
```java
// Entity con domain methods
public class SeatInventory {
    public void reserve(String bookingCode, String userId) {
        ensureAvailable();  // Validation
        this.status = SeatStatus.RESERVED;
        touch();
    }
}
```

### Event-Driven Saga
```java
@KafkaListener(topics = "payment.failed")
public void onPaymentFailed(PaymentFailedEvent event) {
    // Compensación: liberar asientos
    seatReservationUseCase.releaseSeats(event.getBookingCode());
}
```

### MapStruct
```java
@Mapper(componentModel = "spring")
public interface SeatInventoryMapper {
    @Mapping(source = "key", target = "bookingCode")
    SeatReservationRequestDTO eventToRequestDTO(BookingCreatedEvent event);
}
```

---

## 📁 Archivos Actualizados

| Archivo | Descripción |
|---------|-------------|
| `postman_saga_collection_updated.json` | Colección con flujos success/failure/compensation |
| `sql_validation_queries_updated.sql` | Queries para validar enums y consistencia |
| `QUICK_START.md` | Este archivo |
| `STARTUP_GUIDE.md` | Guía detallada paso a paso |

---

## ✅ Checklist de Implementación

**Enums:**
- [x] SeatInventory usa SeatStatus enum
- [x] Payment usa PaymentStatus enum
- [x] Booking usa BookingStatus enum

**Domain Methods:**
- [x] SeatInventory: reserve(), release(), reject()
- [x] Payment: approve(), fail(), refund()
- [x] Booking: confirm(), cancel(), fail()

**Event Flow:**
- [x] BookingCreatedEvent → Seat Inventory
- [x] SeatReservedEvent/SeatRejectedEvent → Payment/Booking
- [x] PaymentApprovedEvent/PaymentFailedEvent → Booking/Seat Inventory

**Compensación:**
- [x] PaymentFailed → Seats Released
- [x] SeatRejected → Booking Failed

**MapStruct:**
- [x] Seat Inventory Service
- [ ] Payment Service (mapper creado, pendiente build)
- [ ] Booking Service (pendiente)

---

## 🔧 Troubleshooting

### Seat Inventory no compila
```powershell
mvn -f movie-booking-commons/pom.xml clean install -DskipTests
mvn -f seat-inventory-service/pom.xml clean install -DskipTests
```

### Events no se publican
- Verificar Kafka UI: http://localhost:8080
- Ver logs de cada servicio
- Verificar topics existen:
  ```bash
  docker exec -it kafka-broker kafka-topics --list --bootstrap-server localhost:9092
  ```

### Booking no cambia a CONFIRMED
1. Esperar 3-5 segundos (event processing)
2. Ver logs del booking-service
3. Verificar en Kafka UI que eventos se publicaron
4. Ejecutar SQL query de validación

---

## 💡 Próximos Pasos

1. ✅ Resolve payment-service compilation issue
2. ⏳ Complete booking-service MapStruct migration
3. ⏳ Add integration tests
4. ⏳ Add distributed tracing (Zipkin/Jaeger)
5. ⏳ Implement transactional outbox pattern

---

**Estado:** ✅ Seat Inventory WORKING | 🔄 Payment/Booking in progress  
**Última prueba exitosa:** 19-Nov-2024

¡El sistema está listo para testing de saga choreography! 🎉
