# 🎬 Saga Coreografiada - Reserva de Cine (Spring Boot + Kafka + MySQL)

Este proyecto implementa una arquitectura **Saga Coreografiada** usando **Kafka como bus de eventos** para coordinar 3 microservicios independientes:

```
booking-service → seat-inventory-service → payment-service
```

Cada servicio publica y escucha eventos para mantener la consistencia eventual sin transacciones distribuidas.

---

## 📌 Microservicios incluidos

| Servicio               | Puerto | Descripción                         |
| ---------------------- | ------ | ----------------------------------- |
| booking-service        | 9191   | Inicia la reserva y publica eventos |
| seat-inventory-service | 9292   | Valida y bloquea asientos           |
| payment-service        | 9393   | Simula pago y emite eventos         |

---

## 🧱 Tecnologías

* Spring Boot 3+
* JDK 21
* Spring Kafka
* Spring Data JPA
* MySQL 8
* Docker & Docker Compose
* Kafka + Kafka UI
* Springdoc OpenAPI (solo booking-service)
* Saga Choreography Pattern

---

## 🧩 Arquitectura Saga Coreografiada

### 🔄 Diagrama del flujo

```
[Booking Service]
    | (event: BookingCreated)
    v
[Seat Inventory Service]
    | (event: SeatReserved / SeatRejected)
    v
[Payment Service]
    | (event: PaymentApproved / PaymentFailed)
    v
[Booking Service]
    (final status: PENDING / CONFIRMED / CANCELLED)
```

### ✔ Principios Clave

* No hay un **coordinador central**
* La **lógica vive en los microservicios**
* Comunicación vía **eventos Kafka**
* **Consistencia eventual**
* Cada servicio tiene su **propia base de datos(Para Producción)- Para pruebas una unica DB.**

---

## 📂 Estructura del proyecto

```
.
├── booking-service
├── movie-booking-commons
├── seat-inventory-service
├── payment-service
└── docker-compose.yml
```

---

## 🚀 Puesta en marcha con Docker

### 1️⃣ Levantar infraestructura base (DB + Kafka)

```bash
docker-compose up -d
```

### 2️⃣ Ver contenedores

```bash
docker ps
```

### 3️⃣ Ver logs de Kafka

```bash
docker logs -f kafka-broker
```

### 4️⃣ Ver base de datos MySQL

```bash
docker exec -it mysql-db mysql -u root -p
```

Password:
```
Password
```

### 5️⃣ Acceder a Kafka UI

👉 [http://localhost:8080](http://localhost:8080)

---

## 📖 API Docs

### Booking Service (Swagger UI)

👉 [http://localhost:9191/swagger-ui/index.html#/booking-controller/bookSeat](http://localhost:9191/swagger-ui/index.html#/booking-controller/bookSeat)

Ejemplo de request:

```json
{
  "showId": "SHOW_101",
  "seatIds": ["A1","A2"],
  "userId": "Basant",
  "amount": 1000
}
```

---

## 🧪 Validación del proceso Saga

### 1. Ejecutar Booking

```
POST /booking-service
```

### 2. Ver eventos en Kafka UI

Topics esperados:

```
booking.created
seat.reserved
seat.rejected
payment.approved
payment.failed
booking.completed
booking.cancelled
```

### 3. Ver estado en MySQL

```sql
SELECT * FROM booking;
SELECT * FROM seat_inventory;
SELECT * FROM payment;
```

---

## 🔧 Comandos útiles

### Ver topic list

```bash
docker exec -it kafka-broker kafka-topics --bootstrap-server localhost:9092 --list
```

### Crear un topic manual

```bash
docker exec -it kafka-broker kafka-topics \
  --bootstrap-server localhost:9092 \
  --create --topic example --partitions 1 --replication-factor 1
```

### Consumir mensajes

```bash
docker exec -it kafka-broker kafka-console-consumer \
  --bootstrap-server localhost:9092 --topic booking.created --from-beginning
```

---

## 💡 ¿Por qué Saga Coreografiada?

### Ventajas

✔ No hay dependencia de un orquestador central
✔ Servicios desacoplados
✔ Escalable
✔ Resiliente
✔ Orientado a eventos

### Desventajas

⚠ Difícil rastrear el flujo
⚠ Lógica distribuida
⚠ Compensaciones manuales
⚠ Debug + trazabilidad más compleja

---

## 🗄 Configuración usada

### MySQL

* database: `cine_reservas_saga`
* port: `3306`
* user: `root`
* pass: `Password`

### Kafka

* broker: `localhost:9092`
* UI: `http://localhost:8080`

---

## 🧹 Detener todo

```bash
docker-compose down
```

Con volúmenes:

```bash
docker-compose down -v
```

---

## 📌 Próximos pasos recomendados

☑ Agregar observabilidad (Sleuth / OpenTelemetry / Zipkin)
☑ Agregar compensación explícita
☑ Agregar dead letter topics
☑ Agregar retries con backoff
☑ Crear diagramas de secuencia / C4
☑ Mejorar resiliencia con transactional outbox

---

## ⭐ Créditos

Autor: **<Tu nombre>**
Arquitectura: **Saga Coreografiada con Kafka**
Versión: `v1.0`

---

## 📎 ¿Quieres que te agregue?

✔ Diagramas Mermaid
✔ Ejemplos reales de eventos JSON
✔ Script de k6/JMeter
✔ Diagrama completo de tópicos + flujo
✔ Ejemplo de compensación
✔ Insomnia / Postman collection

Solo dime y lo agrego.
