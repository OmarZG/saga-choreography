-- =========================================
-- SQL VALIDATION QUERIES - Movie Booking Saga
-- =========================================
-- Actualizado para reflejar uso de enums:
-- - BookingStatus: PENDING, CONFIRMED, CANCELLED, FAILED
-- - PaymentStatus: PENDING, APPROVED, REJECTED, FAILED, REFUNDED
-- - SeatStatus: AVAILABLE, RESERVED, REJECTED
-- =========================================

USE cine_reservas_saga;

-- =========================================
-- 1. HEALTH CHECK - Verificar tablas
-- =========================================

-- Ver todas las tablas
SHOW TABLES;

-- Verificar estructura de tablas
DESCRIBE booking;
DESCRIBE seat_inventory;
DESCRIBE payment;

-- =========================================
-- 2. BOOKINGS - Estado de reservas
-- =========================================

-- Ver TODOS los bookings con sus estados (enum)
SELECT 
    booking_code,
    user_id,
    show_id,
    amount,
    status,              -- Enum: PENDING, CONFIRMED, CANCELLED, FAILED
    created_at,
    updated_at
FROM 
    booking
ORDER BY 
    created_at DESC;

-- Bookings por estado
SELECT 
    status, 
    COUNT(*) as count
FROM 
    booking
GROUP BY 
    status;

-- Bookings PENDIENTES (esperando confirmación)
SELECT * FROM booking WHERE status = 'PENDING';

-- Bookings CONFIRMADOS (saga exitosa)
SELECT * FROM booking WHERE status = 'CONFIRMED';

-- Bookings CANCELADOS (pago falló y se compensó)
SELECT * FROM booking WHERE status = 'CANCELLED';

-- Bookings FALLIDOS (asientos no disponibles)
SELECT * FROM booking WHERE status = 'FAILED';

-- Ver último booking creado
SELECT * FROM booking ORDER BY created_at DESC LIMIT 1;

-- =========================================
-- 3. SEAT INVENTORY - Estado de asientos
-- =========================================

-- Ver TODOS los asientos con sus estados (enum)
SELECT 
    id,
    show_id,
    seat_id,
    status,              -- Enum: AVAILABLE, RESERVED, REJECTED
    booking_code,
    user_id,
    created_at,
    updated_at
FROM 
    seat_inventory
ORDER BY 
    show_id, seat_id;

-- Asientos por estado
SELECT 
    status, 
    COUNT(*) as count
FROM 
    seat_inventory
GROUP BY 
    status;

-- Asientos DISPONIBLES para reservar
SELECT * FROM seat_inventory WHERE status = 'AVAILABLE';

-- Asientos RESERVADOS actualmente
SELECT 
    seat_id,
    booking_code,
    user_id,
    updated_at
FROM 
    seat_inventory 
WHERE 
    status = 'RESERVED'
ORDER BY 
    updated_at DESC;

-- Asientos DISPONIBLES para un show específico
SELECT * 
FROM seat_inventory 
WHERE show_id = 'SHOW_101' AND status = 'AVAILABLE'
ORDER BY seat_id;

-- Asientos reservados para un booking específico
SELECT * 
FROM seat_inventory 
WHERE booking_code = 'BOOKING_abc123';  -- Reemplazar con booking_code real

-- =========================================
-- 4. PAYMENTS - Estado de pagos
-- =========================================

-- Ver TODOS los pagos con sus estados (enum)
SELECT 
    id,
    booking_code,
    user_id,
    amount,
    status,              -- Enum: PENDING, APPROVED, REJECTED, FAILED, REFUNDED
    transaction_id,
    failure_reason,
    created_at,
    updated_at
FROM 
    payment
ORDER BY 
    created_at DESC;

-- Pagos por estado
SELECT 
    status, 
    COUNT(*) as count
FROM 
    payment
GROUP BY 
    status;

-- Pagos APROBADOS
SELECT * FROM payment WHERE status = 'APPROVED';

-- Pagos FALLIDOS (con razón)
SELECT 
    booking_code,
    amount,
    failure_reason,
    created_at
FROM 
    payment 
WHERE 
    status = 'FAILED'
ORDER BY 
    created_at DESC;

-- Pagos REFUNDED (compensados)
SELECT * FROM payment WHERE status = 'REFUNDED';

-- Pago específico por booking code
SELECT * 
FROM payment 
WHERE booking_code = 'BOOKING_abc123';  -- Reemplazar con booking_code real

-- =========================================
-- 5. SAGA FLOW ANALYSIS - Vista completa
-- =========================================

-- Vista completa del flujo de saga (BOOKING + SEATS + PAYMENT)
SELECT 
    b.booking_code,
    b.user_id,
    b.show_id,
    b.amount,
    b.status as booking_status,
    GROUP_CONCAT(DISTINCT s.seat_id ORDER BY s.seat_id) as seats,
    s.status as seat_status,
    p.status as payment_status,
    p.transaction_id,
    p.failure_reason,
    b.created_at as booking_time,
    p.created_at as payment_time
FROM 
    booking b
LEFT JOIN 
    seat_inventory s ON b.booking_code = s.booking_code
LEFT JOIN 
    payment p ON b.booking_code = p.booking_code
GROUP BY 
    b.booking_code, b.user_id, b.show_id, b.amount, b.status, 
    s.status, p.status, p.transaction_id, p.failure_reason, 
    b.created_at, p.created_at
ORDER BY 
    b.created_at DESC;

-- =========================================
-- 6. CONSISTENCY CHECKS - Validaciones
-- =========================================

-- Bookings CONFIRMADOS sin payment APPROVED (inconsistencia)
SELECT 
    b.booking_code,
    b.status as booking_status,
    COALESCE(p.status, 'NO_PAYMENT') as payment_status
FROM 
    booking b
LEFT JOIN 
    payment p ON b.booking_code = p.booking_code
WHERE 
    b.status = 'CONFIRMED' 
    AND (p.status IS NULL OR p.status != 'APPROVED');

-- Bookings CONFIRMADOS sin asientos RESERVED (inconsistencia)
SELECT 
    b.booking_code,
    b.status as booking_status,
    COUNT(s.id) as reserved_seats
FROM 
    booking b
LEFT JOIN 
    seat_inventory s ON b.booking_code = s.booking_code AND s.status = 'RESERVED'
WHERE 
    b.status = 'CONFIRMED'
GROUP BY 
    b.booking_code, b.status
HAVING 
    reserved_seats = 0;

-- Payment APPROVED sin booking CONFIRMED (posible inconsistencia temporal)
SELECT 
    p.booking_code,
    p.status as payment_status,
    b.status as booking_status
FROM 
    payment p
LEFT JOIN 
    booking b ON p.booking_code = b.booking_code
WHERE 
    p.status = 'APPROVED' 
    AND (b.status IS NULL OR b.status != 'CONFIRMED');

-- Asientos RESERVED sin booking válido
SELECT 
    s.booking_code,
    s.seat_id,
    s.status as seat_status,
    COALESCE(b.status, 'NO_BOOKING') as booking_status
FROM 
    seat_inventory s
LEFT JOIN 
    booking b ON s.booking_code = b.booking_code
WHERE 
    s.status = 'RESERVED' 
    AND (b.status IS NULL OR b.status NOT IN ('PENDING', 'CONFIRMED'));

-- =========================================
-- 7. COMPENSATION VERIFICATION
-- =========================================

-- Verificar compensación: Payment FAILED → Seats AVAILABLE
SELECT 
    p.booking_code,
    p.status as payment_status,
    p.failure_reason,
    GROUP_CONCAT(s.seat_id) as seats,
    s.status as seat_status
FROM 
    payment p
LEFT JOIN 
    seat_inventory s ON p.booking_code = s.booking_code
WHERE 
    p.status = 'FAILED'
GROUP BY 
    p.booking_code, p.status, p.failure_reason, s.status;

-- Bookings CANCELLED con asientos liberados
SELECT 
    b.booking_code,
    b.status as booking_status,
    COUNT(s.id) as total_seats,
    SUM(CASE WHEN s.status = 'AVAILABLE' THEN 1 ELSE 0 END) as available_seats
FROM 
    booking b
LEFT JOIN 
    seat_inventory s ON b.booking_code = s.booking_code
WHERE 
    b.status = 'CANCELLED'
GROUP BY 
    b.booking_code, b.status;

-- =========================================
-- 8. PERFORMANCE & STATISTICS
-- =========================================

-- Tasa de éxito de bookings
SELECT 
    ROUND(SUM(CASE WHEN status = 'CONFIRMED' THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) as success_rate_percent,
    SUM(CASE WHEN status = 'CONFIRMED' THEN 1 ELSE 0 END) as successful,
    SUM(CASE WHEN status IN ('CANCELLED', 'FAILED') THEN 1 ELSE 0 END) as failed,
    COUNT(*) as total
FROM 
    booking;

-- Tasa de aprobación de pagos
SELECT 
    ROUND(SUM(CASE WHEN status = 'APPROVED' THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) as approval_rate_percent,
    SUM(CASE WHEN status = 'APPROVED' THEN 1 ELSE 0 END) as approved,
    SUM(CASE WHEN status = 'FAILED' THEN 1 ELSE 0 END) as failed,
    COUNT(*) as total
FROM 
    payment;

-- Uso de asientos por show
SELECT 
    show_id,
    COUNT(*) as total_seats,
    SUM(CASE WHEN status = 'AVAILABLE' THEN 1 ELSE 0 END) as available,
    SUM(CASE WHEN status = 'RESERVED' THEN 1 ELSE 0 END) as reserved,
    ROUND(SUM(CASE WHEN status = 'RESERVED' THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) as occupancy_rate
FROM 
    seat_inventory
GROUP BY 
    show_id;

-- =========================================
-- 9. CLEANUP - Limpieza de datos de prueba
-- =========================================

-- CUIDADO: Usar solo en ambiente de desarrollo

-- Eliminar todos los datos (mantener estructura)
-- DELETE FROM payment;
-- DELETE FROM seat_inventory WHERE booking_code IS NOT NULL;
-- UPDATE seat_inventory SET status = 'AVAILABLE', booking_code = NULL, user_id = NULL;
-- DELETE FROM booking;

-- Resetear auto_increment
-- ALTER TABLE booking AUTO_INCREMENT = 1;
-- ALTER TABLE payment AUTO_INCREMENT = 1;
-- ALTER TABLE seat_inventory AUTO_INCREMENT = 1;

-- =========================================
-- FIN
-- =========================================
