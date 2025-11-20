-- ============================================================
-- SQL Queries para Validar Datos - Saga Choreography
-- Base de datos: cine_reservas_saga
-- ============================================================

-- 1. VALIDAR TABLA BOOKINGS (booking-service)
-- ============================================================

-- Listar todos los bookings
SELECT 
    id,
    booking_code,
    user_id,
    show_id,
    status,
    total_amount,
    created_at,
    updated_at
FROM bookings
ORDER BY created_at DESC;

-- Bookings pendientes (PENDING)
SELECT 
    booking_code,
    user_id,
    status,
    total_amount
FROM bookings
WHERE status = 'PENDING'
ORDER BY created_at DESC;

-- Bookings confirmados (CONFIRMED)
SELECT 
    booking_code,
    user_id,
    status,
    total_amount
FROM bookings
WHERE status = 'CONFIRMED'
ORDER BY created_at DESC;

-- Contar bookings por estado
SELECT 
    status,
    COUNT(*) as cantidad
FROM bookings
GROUP BY status;


-- 2. VALIDAR TABLA SEAT_INVENTORY (seat-inventory-service)
-- ============================================================

-- Listar todos los asientos
SELECT 
    id,
    theatre_id,
    show_id,
    seat_code,
    status,
    locked_by_booking_code,
    created_at,
    updated_at
FROM seat_inventory
ORDER BY theatre_id, show_id, seat_code;

-- Asientos disponibles por función
SELECT 
    show_id,
    COUNT(*) as asientos_disponibles
FROM seat_inventory
WHERE status = 'AVAILABLE'
GROUP BY show_id;

-- Asientos reservados por función
SELECT 
    show_id,
    COUNT(*) as asientos_reservados
FROM seat_inventory
WHERE status = 'RESERVED'
GROUP BY show_id;

-- Asientos bloqueados (pending confirmation)
SELECT 
    show_id,
    seat_code,
    locked_by_booking_code,
    status
FROM seat_inventory
WHERE status = 'LOCKED'
ORDER BY show_id, seat_code;

-- Resumen de estatus por función
SELECT 
    show_id,
    status,
    COUNT(*) as cantidad
FROM seat_inventory
GROUP BY show_id, status
ORDER BY show_id, status;

-- Asientos de una función específica
SELECT 
    seat_code,
    status,
    locked_by_booking_code,
    updated_at
FROM seat_inventory
WHERE show_id = 'SHOW_101'
ORDER BY seat_code;


-- 3. VALIDAR TABLA PAYMENTS (payment-service)
-- ============================================================

-- Listar todos los pagos
SELECT 
    id,
    booking_code,
    user_id,
    amount,
    status,
    payment_method,
    created_at,
    updated_at
FROM payments
ORDER BY created_at DESC;

-- Pagos aprobados (APPROVED)
SELECT 
    booking_code,
    user_id,
    amount,
    status
FROM payments
WHERE status = 'APPROVED'
ORDER BY created_at DESC;

-- Pagos rechazados (FAILED)
SELECT 
    booking_code,
    user_id,
    amount,
    status,
    updated_at
FROM payments
WHERE status = 'FAILED'
ORDER BY created_at DESC;

-- Contar pagos por estado
SELECT 
    status,
    COUNT(*) as cantidad
FROM payments
GROUP BY status;

-- Monto total de pagos aprobados
SELECT 
    SUM(amount) as total_aprobado,
    COUNT(*) as cantidad_transacciones
FROM payments
WHERE status = 'APPROVED';


-- 4. VALIDAR INTEGRIDAD - Reconciliación
-- ============================================================

-- Bookings sin pagos correspondientes
SELECT 
    b.booking_code,
    b.status as booking_status,
    p.status as payment_status,
    COALESCE(p.status, 'NO_PAYMENT') as estado_pago
FROM bookings b
LEFT JOIN payments p ON b.booking_code = p.booking_code
WHERE b.status = 'CONFIRMED' AND p.id IS NULL;

-- Pagos sin booking correspondiente (datos huérfanos)
SELECT 
    p.booking_code,
    p.amount,
    p.status
FROM payments p
LEFT JOIN bookings b ON p.booking_code = b.booking_code
WHERE b.id IS NULL;

-- Asientos reservados sin booking activo
SELECT 
    si.show_id,
    si.seat_code,
    si.status,
    si.locked_by_booking_code
FROM seat_inventory si
LEFT JOIN bookings b ON si.locked_by_booking_code = b.booking_code
WHERE si.status = 'RESERVED' AND b.id IS NULL;

-- Funciones con asientos inconsistentes
SELECT 
    show_id,
    COUNT(CASE WHEN status = 'AVAILABLE' THEN 1 END) as disponibles,
    COUNT(CASE WHEN status = 'LOCKED' THEN 1 END) as bloqueados,
    COUNT(CASE WHEN status = 'RESERVED' THEN 1 END) as reservados,
    COUNT(*) as total
FROM seat_inventory
GROUP BY show_id;


-- 5. MONITOREO - Datos de Prueba
-- ============================================================

-- Total de registros en todas las tablas
SELECT 
    (SELECT COUNT(*) FROM bookings) as total_bookings,
    (SELECT COUNT(*) FROM seat_inventory) as total_seats,
    (SELECT COUNT(*) FROM payments) as total_payments;

-- Booking más reciente
SELECT 
    booking_code,
    user_id,
    status,
    total_amount,
    created_at
FROM bookings
ORDER BY created_at DESC
LIMIT 1;

-- Asientos bloqueados (en proceso de reserva)
SELECT 
    si.show_id,
    COUNT(*) as bloqueados
FROM seat_inventory si
WHERE si.status = 'LOCKED'
GROUP BY si.show_id;

-- Pagos en proceso (si existen)
SELECT 
    booking_code,
    user_id,
    amount,
    status
FROM payments
WHERE status = 'PENDING'
ORDER BY created_at DESC;
