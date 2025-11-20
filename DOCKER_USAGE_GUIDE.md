# 🐳 GUÍA DE USO - Docker Compose

## Estructura de Archivos

```
.
├── docker-compose.yml           # ← Original (MySQL + Kafka) con app-network
├── docker-compose-infra.yml     # ← Infraestructura (MySQL + Kafka + Kafka UI) con saga-network
├── docker-compose-services.yml  # ← Servicios Java (Booking + Seat + Payment)
├── booking-service/Dockerfile
├── seat-inventory-service/Dockerfile
└── payment-service/Dockerfile
```

---

## ✅ RESPUESTA A TU PREGUNTA

**¿Necesitas cambiar documentación o Postman?**

### ❌ NO, NO necesitas cambiar NADA

**Razón:** Los puertos son los mismos:
- Booking: `9191` (igual que antes)
- Seat Inventory: `9292` (igual que antes)
- Payment: `9393` (igual que antes)

✅ **Postman collection** sigue funcionando igual  
✅ **SQL queries** siguen funcionando igual  
✅ **QUICK_START.md** y **STARTUP_GUIDE.md** siguen siendo válidos

**Lo único que cambia:** En lugar de ejecutar `mvn spring-boot:run` en 3 terminales, ejecutas `docker-compose up` 🎉

---

## 🚀 USO SEPARADO (Como lo pediste)

### Opción 1: Solo Infraestructura (MySQL + Kafka)

```powershell
# Levantar solo base de datos y messaging
docker-compose -f docker-compose-infra.yml up -d

# Verificar
docker-compose ps
```

Luego ejecutas servicios Java manualmente:
```powershell
mvn -f seat-inventory-service/pom.xml spring-boot:run
```

### Opción 2: Solo Servicios Java (requiere infraestructura corriendo)

```powershell
# Primero asegurar que infraestructura está corriendo
docker-compose -f docker-compose-infra.yml up -d

# Luego levantar servicios Java
docker-compose -f docker-compose-services.yml up -d

# Verificar
docker-compose -f docker-compose-services.yml ps
```

### Opción 3: TODO junto (full stack)

```powershell
# Levantar infraestructura
docker-compose -f docker-compose-infra.yml up -d

# Levantar servicios
docker-compose -f docker-compose-services.yml up -d

# Ver logs de todos los servicios Java
docker-compose -f docker-compose-services.yml logs -f
```

---

## 📝 PREPARACIÓN (Solo Primera Vez)

### 1. Compilar JARs

```powershell
# Commons
mvn -f movie-booking-commons/pom.xml clean install -DskipTests

# Servicios
mvn -f booking-service/pom.xml clean package -DskipTests
mvn -f seat-inventory-service/pom.xml clean package -DskipTests
mvn -f payment-service/pom.xml clean package -DskipTests
```

### 2. Construir Imágenes Docker

```powershell
docker-compose -f docker-compose-services.yml build
```

Esto creará 3 imágenes:
- `saga-choreography-booking-service`
- `saga-choreography-seat-inventory-service`
- `saga-choreography-payment-service`

---

## 🎯 COMANDOS ÚTILES

### Ver Logs

```powershell
# Todos los servicios
docker-compose -f docker-compose-services.yml logs -f

# Solo booking
docker-compose -f docker-compose-services.yml logs -f booking-service

# Solo seat-inventory  
docker-compose -f docker-compose-services.yml logs -f seat-inventory-service

# Solo payment
docker-compose -f docker-compose-services.yml logs -f payment-service
```

### Reiniciar un Servicio

```powershell
docker-compose -f docker-compose-services.yml restart booking-service
```

### Rebuild (después de cambios en código)

```powershell
# Recompilar JAR
mvn -f booking-service/pom.xml clean package -DskipTests

# Rebuild imagen
docker-compose -f docker-compose-services.yml build booking-service

# Recrear contenedor
docker-compose -f docker-compose-services.yml up -d --force-recreate booking-service
```

### Detener Todo

```powershell
# Detener servicios Java
docker-compose -f docker-compose-services.yml down

# Detener infraestructura
docker-compose down

# Detener TODO y borrar volúmenes
docker-compose down -v
docker-compose -f docker-compose-services.yml down -v
```

---

## ✅ VENTAJAS de esta Separación

| Aspecto | Beneficio |
|---------|-----------|
| **Reutilizable** | Infraestructura puede usarse para otros proyectos |
| **Desarrollo** | Puedes ejecutar servicios localmente con `mvn spring-boot:run` |
| **Debugging** | Más fácil debuggear un servicio local conectado a infra Docker |
| **CI/CD** | Puedes deployar solo servicios sin tocar infraestructura |
| **Velocidad** | No reconstruir infraestructura cada vez |

---

## 🧪 FLUJO COMPLETO DE TESTING

```powershell
# 1. Levantar infraestructura (solo una vez)
docker-compose -f docker-compose-infra.yml up -d

# 2. Levantar servicios
docker-compose -f docker-compose-services.yml up -d

# 3. Esperar que estén healthy
docker-compose -f docker-compose-services.yml ps

# 4. Probar con Postman (puertos siguen siendo 9191, 9292, 9393)
# Importar: postman_saga_collection_updated.json
# Ejecutar: "Step 1 - Create Booking"

# 5. Ver logs si algo falla
docker-compose -f docker-compose-services.yml logs -f seat-inventory-service
```

---

## 🆘 TROUBLESHOOTING

### Red no existe

```powershell
# Crear red manualmente
docker network create saga-network

# O reiniciar infraestructura
docker-compose down
docker-compose up -d
```

### Servicios no se conectan a MySQL

Verificar que `mysql-db` está en la red:
```powershell
docker network inspect saga-network
```

### Puerto ya en uso

```powershell
# Detener servicios locales primero
netstat -ano | findstr :9191
taskkill /PID <PID> /F
```

---

## 📌 RESUMEN

**TU PREGUNTA:**  
> ¿Si generas el archivo compose para los servicios, se tiene que adecuar algo de la documentación y colección de postman?

**RESPUESTA:**  
### ❌ NO - Nada que cambiar

- Postman: ✅ Usa mismos puertos (9191, 9292, 9393)
- SQL Queries: ✅ MySQL sigue siendo `localhost:3306`
- Documentación: ✅ URLs siguen siendo `localhost:919X`

**Lo único nuevo:** Puedes usar Docker en lugar de Maven para ejecutar servicios 🚀

---

**Archivos Creados:**
- ✅ `docker-compose-services.yml` (servicios Java)
- ✅ `booking-service/Dockerfile`
- ✅ `seat-inventory-service/Dockerfile`
- ✅ `payment-service/Dockerfile`
- ✅ `docker-compose.yml` (actualizado con red `saga-network`)
