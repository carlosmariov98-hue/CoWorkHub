-- =====================================================================
-- CoWorkHub - Datos de prueba (import.sql)
-- Hibernate lo ejecuta al arrancar porque ddl-auto=create.
-- Un INSERT por línea. Orden respetando las FK.
-- Fechas relativas a CURDATE() para que siempre haya reservas futuras.
-- Usuarios: admin/admin123 · recepcion/recepcion123 · ana/ana123 · juan/juan123
-- =====================================================================

-- 1) Sedes
INSERT INTO locations (id, name, city, address, opening_time, closing_time) VALUES (1, 'CoWork Centro', 'Bogotá', 'Calle 72 # 10-34', '07:00:00', '20:00:00');
INSERT INTO locations (id, name, city, address, opening_time, closing_time) VALUES (2, 'CoWork Poblado', 'Medellín', 'Carrera 43A # 1-50', '08:00:00', '18:00:00');

-- 2) Equipamiento
INSERT INTO equipment (id, name) VALUES (1, 'Proyector');
INSERT INTO equipment (id, name) VALUES (2, 'Pizarra');
INSERT INTO equipment (id, name) VALUES (3, 'Videoconferencia');
INSERT INTO equipment (id, name) VALUES (4, 'Televisor');

-- 3) Salas (la 6 está inactiva)
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (1, 'Sala Andes', 'MEETING_ROOM', 10, 50000.00, true, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (2, 'Sala Caribe', 'MEETING_ROOM', 6, 35000.00, true, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (3, 'Oficina 101', 'PRIVATE_OFFICE', 4, 40000.00, true, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (4, 'Escritorio Flex A', 'DESK', 1, 12000.00, true, 1);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (5, 'Sala Pacífico', 'MEETING_ROOM', 8, 45000.00, true, 2);
INSERT INTO rooms (id, name, type, capacity, hourly_rate, active, location_id) VALUES (6, 'Oficina 201', 'PRIVATE_OFFICE', 3, 30000.00, false, 2);

-- 4) Equipamiento por sala (N:N)
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 1);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (1, 3);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (2, 2);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (2, 4);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (3, 4);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (5, 1);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (5, 3);
INSERT INTO room_equipment (room_id, equipment_id) VALUES (6, 2);

-- 5) Servicios adicionales
INSERT INTO additional_services (id, name, unit_price) VALUES (1, 'Estación de café', 8000.00);
INSERT INTO additional_services (id, name, unit_price) VALUES (2, 'Refrigerio', 15000.00);
INSERT INTO additional_services (id, name, unit_price) VALUES (3, 'Parqueadero', 12000.00);

-- 6) Planes (overage_discount en %)
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (1, 'Flex', 0, 0.00, 3);
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (2, 'Profesional', 10, 10.00, 4);
INSERT INTO membership_plans (id, name, included_hours_per_month, overage_discount, max_active_bookings) VALUES (3, 'Empresarial', 20, 20.00, 6);

-- 7) Miembros (Pedro está suspendido)
INSERT INTO members (id, document_number, full_name, email, status, plan_id) VALUES (1, '1010101010', 'Ana María Gómez', 'ana.gomez@correo.com', 'ACTIVE', 2);
INSERT INTO members (id, document_number, full_name, email, status, plan_id) VALUES (2, '1020202020', 'Juan Pérez', 'juan.perez@correo.com', 'ACTIVE', 1);
INSERT INTO members (id, document_number, full_name, email, status, plan_id) VALUES (3, '1030303030', 'Laura Martínez', 'laura.martinez@correo.com', 'ACTIVE', 3);
INSERT INTO members (id, document_number, full_name, email, status, plan_id) VALUES (4, '1040404040', 'Pedro Ramírez', 'pedro.ramirez@correo.com', 'SUSPENDED', 1);
INSERT INTO members (id, document_number, full_name, email, status, plan_id) VALUES (5, '1050505050', 'Sofía Torres', 'sofia.torres@correo.com', 'ACTIVE', 2);

-- 8) Cuentas de usuario (contraseñas BCrypt)
INSERT INTO user_accounts (id, username, password, role, member_id) VALUES (1, 'admin', '$2a$10$M3WUFZIIVb190HSVG0tfQO2QikW2P/cy0JN2uWat58Gw4YmXTXW86', 'ADMIN', NULL);
INSERT INTO user_accounts (id, username, password, role, member_id) VALUES (2, 'recepcion', '$2a$10$H5BmeG2A6mPHbMMz0jbP0u5BneKs4DRzGxcSjtDx5Rsltz8c9Kona', 'RECEPTIONIST', NULL);
INSERT INTO user_accounts (id, username, password, role, member_id) VALUES (3, 'ana', '$2a$10$48RHJ0lWziC2Z3aQhc3O1uIbWm30OJM69839d3z6YVfNum6x5cWKm', 'MEMBER', 1);
INSERT INTO user_accounts (id, username, password, role, member_id) VALUES (4, 'juan', '$2a$10$uExtvchlRETxVF8ca72ZNeg9bMC98bbjZYBW3FauiASYnrkOaNt4K', 'MEMBER', 2);

-- 9) Reservas (15: 4 PENDING, 3 CONFIRMED, 5 COMPLETED, 3 CANCELLED)
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (1, 1, 1, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '09:00:00'), TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '11:00:00'), 6, 'CONFIRMED', 0.00, 138000.00, 138000.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (2, 2, 2, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '10:00:00'), TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '12:00:00'), 4, 'PENDING', 70000.00, 32000.00, 102000.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (3, 3, 3, TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '08:00:00'), TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '12:00:00'), 3, 'CONFIRMED', 0.00, 0.00, 0.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (4, 5, 5, TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '14:00:00'), TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '16:00:00'), 5, 'PENDING', 0.00, 24000.00, 24000.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (5, 4, 2, TIMESTAMP(CURDATE() + INTERVAL 3 DAY, '09:00:00'), TIMESTAMP(CURDATE() + INTERVAL 3 DAY, '13:00:00'), 1, 'CONFIRMED', 48000.00, 0.00, 48000.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (6, 1, 3, TIMESTAMP(CURDATE() + INTERVAL 3 DAY, '14:00:00'), TIMESTAMP(CURDATE() + INTERVAL 3 DAY, '17:00:00'), 8, 'PENDING', 0.00, 0.00, 0.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (7, 5, 1, TIMESTAMP(CURDATE() + INTERVAL 5 DAY, '10:00:00'), TIMESTAMP(CURDATE() + INTERVAL 5 DAY, '11:30:00'), 4, 'PENDING', 0.00, 0.00, 0.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (8, 1, 1, TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '09:00:00'), TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '10:00:00'), 5, 'COMPLETED', 0.00, 40000.00, 40000.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (9, 2, 2, TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '15:00:00'), TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '17:00:00'), 3, 'COMPLETED', 70000.00, 45000.00, 115000.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (10, 6, 4, TIMESTAMP(CURDATE() - INTERVAL 10 DAY, '10:00:00'), TIMESTAMP(CURDATE() - INTERVAL 10 DAY, '12:00:00'), 2, 'COMPLETED', 60000.00, 0.00, 60000.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (11, 3, 5, TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '13:00:00'), TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '15:00:00'), 2, 'COMPLETED', 0.00, 0.00, 0.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (12, 1, 2, TIMESTAMP(CURDATE() + INTERVAL 4 DAY, '09:00:00'), TIMESTAMP(CURDATE() + INTERVAL 4 DAY, '10:00:00'), 2, 'CANCELLED', 50000.00, 0.00, 50000.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (13, 5, 2, TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '09:00:00'), TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '11:00:00'), 2, 'CANCELLED', 90000.00, 0.00, 90000.00, 45000.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (14, 4, 5, TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '08:00:00'), TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '12:00:00'), 1, 'COMPLETED', 0.00, 0.00, 0.00, 0.00);
INSERT INTO bookings (id, room_id, member_id, start_time, end_time, attendees, status, room_cost, services_cost, total_cost, cancellation_fee) VALUES (15, 2, 4, TIMESTAMP(CURDATE() - INTERVAL 15 DAY, '10:00:00'), TIMESTAMP(CURDATE() - INTERVAL 15 DAY, '11:00:00'), 2, 'CANCELLED', 35000.00, 0.00, 35000.00, 0.00);

-- 10) Servicios de cada reserva (applied_unit_price = precio al momento de agregarlo)
INSERT INTO booking_items (id, booking_id, service_id, quantity, applied_unit_price) VALUES (1, 1, 1, 6, 8000.00);
INSERT INTO booking_items (id, booking_id, service_id, quantity, applied_unit_price) VALUES (2, 1, 2, 6, 15000.00);
INSERT INTO booking_items (id, booking_id, service_id, quantity, applied_unit_price) VALUES (3, 2, 1, 4, 8000.00);
INSERT INTO booking_items (id, booking_id, service_id, quantity, applied_unit_price) VALUES (4, 4, 3, 2, 12000.00);
INSERT INTO booking_items (id, booking_id, service_id, quantity, applied_unit_price) VALUES (5, 8, 1, 5, 8000.00);
INSERT INTO booking_items (id, booking_id, service_id, quantity, applied_unit_price) VALUES (6, 9, 2, 3, 15000.00);