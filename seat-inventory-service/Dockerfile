# Dockerfile para Seat Inventory Service
FROM eclipse-temurin:21-jre-alpine

# Metadata
LABEL maintainer="Movie Booking Saga Team"
LABEL service="seat-inventory-service"

# Crear directorio de trabajo
WORKDIR /app

# Copiar el JAR compilado
COPY target/seat-inventory-service-0.0.1-SNAPSHOT.jar app.jar

# Exponer puerto
EXPOSE 9292

# Healthcheck
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:9292/actuator/health || exit 1

# Ejecutar aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]
