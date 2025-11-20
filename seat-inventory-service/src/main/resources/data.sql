-- ============================================================
-- Data.sql Updated - Datos de Prueba Iniciales
-- Compatible con Enum: SeatStatus (AVAILABLE, RESERVED, REJECTED)
-- ============================================================

-- ============================================================
-- 1. SHOW_101 (Película Vengadores) - Mix de estados
-- ============================================================

-- Asientos DISPONIBLES (Para pruebas de éxito)
INSERT INTO seat_inventory (show_id, seat_id, status, booking_code, user_id, created_at, updated_at) VALUES
('SHOW_101', 'A1', 'AVAILABLE', NULL, NULL, NOW(), NOW()),
('SHOW_101', 'A2', 'AVAILABLE', NULL, NULL, NOW(), NOW()),
('SHOW_101', 'A3', 'AVAILABLE', NULL, NULL, NOW(), NOW()),
('SHOW_101', 'A4', 'AVAILABLE', NULL, NULL, NOW(), NOW()),
('SHOW_101', 'A5', 'AVAILABLE', NULL, NULL, NOW(), NOW());

-- Asientos RESERVADOS (Para probar rechazo/concurrencia)
-- Si intentas reservar estos, deberías recibir SeatRejectedEvent
INSERT INTO seat_inventory (show_id, seat_id, status, booking_code, user_id, created_at, updated_at) VALUES
('SHOW_101', 'R1', 'RESERVED', 'BOOKING_EXISTING_1', 'USER_EXISTING', NOW(), NOW()),
('SHOW_101', 'R2', 'RESERVED', 'BOOKING_EXISTING_2', 'USER_EXISTING', NOW(), NOW());

-- ============================================================
-- 2. SHOW_202 (Película Joker) - Todos Disponibles
-- ============================================================
INSERT INTO seat_inventory (show_id, seat_id, status, booking_code, user_id, created_at, updated_at) VALUES
('SHOW_202', 'B1', 'AVAILABLE', NULL, NULL, NOW(), NOW()),
('SHOW_202', 'B2', 'AVAILABLE', NULL, NULL, NOW(), NOW()),
('SHOW_202', 'B3', 'AVAILABLE', NULL, NULL, NOW(), NOW()),
('SHOW_202', 'B4', 'AVAILABLE', NULL, NULL, NOW(), NOW()),
('SHOW_202', 'B5', 'AVAILABLE', NULL, NULL, NOW(), NOW());

-- ============================================================
-- 3. SHOW_303 (Película Oppenheimer) - Todos Disponibles
-- ============================================================
INSERT INTO seat_inventory (show_id, seat_id, status, booking_code, user_id, created_at, updated_at) VALUES
('SHOW_303', 'C1', 'AVAILABLE', NULL, NULL, NOW(), NOW()),
('SHOW_303', 'C2', 'AVAILABLE', NULL, NULL, NOW(), NOW()),
('SHOW_303', 'C3', 'AVAILABLE', NULL, NULL, NOW(), NOW()),
('SHOW_303', 'C4', 'AVAILABLE', NULL, NULL, NOW(), NOW()),
('SHOW_303', 'C5', 'AVAILABLE', NULL, NULL, NOW(), NOW());
