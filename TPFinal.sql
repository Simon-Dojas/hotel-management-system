CREATE DATABASE IF NOT EXISTS Hotel;

-- DATOS DE PRUEBA - SISTEMA HOTEL
USE Hotel;

START TRANSACTION;

-- 1. ADMINISTRADORES
INSERT IGNORE INTO administradores
(id, nombre, usuario, contrasenia) VALUES
(101, 'Simon', 'simon', 'pbkdf2-sha256$600000$eQv/nKiPxRTAIHKergd0CQ$/ReOI9YgaeqsEdxZuMKHnTGT7JyTsQrW+DGb2KdfEK4'),
(102, 'Thaiel', 'thaiel', 'pbkdf2-sha256$600000$PGUjO/YztEnHs9XYJYPXgQ$f8uViqsYwmca6HKjzQ7lxp8sZmfi+EeJclYfz/2eNd8'),
(103, 'Lucia', 'lucia', 'pbkdf2-sha256$600000$R3woJVDI5HOC699COfLgow$DVJficZ2hQH0GNLNzricRK/npD5b32bJdufXTCkr88s');

-- 2. RECEPCIONISTAS
INSERT IGNORE INTO recepcionistas
(id, nombre, usuario, contrasenia) VALUES
(201, 'Martina Lopez', 'martina', 'pbkdf2-sha256$600000$cCAWYTs8WRJIYqZ9Az35zg$URkgOtPQAmKvrZdZ/N+gPVOfXyEgNKoFJ/imRh+3b1I'),
(202, 'Federico Ruiz', 'federico', 'pbkdf2-sha256$600000$wbR2QeOBpge0ALR4fpBt/A$XiiujGunEw4mvRHg+ik05Jyxj2V6TlJovQy7fZXSZcA'),
(203, 'Valentina Gomez', 'valentina', 'pbkdf2-sha256$600000$wfhjm0B3F3WkugP95H1Lyw$+9t+25TCVjPfEERSS9KA8YXFHA5IyEIrv9RuBjYuSA0');

-- 3. PASAJEROS
INSERT IGNORE INTO pasajeros
(dni, nombre, origen, domicilio_origen) VALUES
('40000101', 'Juan Perez', 'Mar del Plata', 'Colon 1250'),
('40000102', 'Camila Torres', 'Balcarce', 'Calle 18 640'),
('40000103', 'Mateo Gonzalez', 'Buenos Aires', 'Santa Fe 2100'),
('40000104', 'Sofia Martinez', 'La Plata', 'Diagonal 74 850'),
('40000105', 'Lucas Fernandez', 'Tandil', 'San Martin 520'),
('40000106', 'Valeria Romero', 'Necochea', 'Av. 59 1440'),
('40000107', 'Nicolas Diaz', 'Olavarria', 'Rivadavia 330'),
('40000108', 'Agustina Silva', 'Miramar', 'Calle 21 715');

-- 4. HABITACIONES
INSERT IGNORE INTO habitaciones
(numero, piso, tipo, estado, motivo_no_disponible) VALUES
(101, 1, 'SIMPLE', 'RESERVADA', ''),
(102, 1, 'DOBLE', 'RESERVADA', ''),
(103, 1, 'DOBLE', 'DISPONIBLE', ''),
(104, 1, 'TRIPLE', 'RESERVADA', ''),
(201, 2, 'SIMPLE', 'RESERVADA', ''),
(202, 2, 'DOBLE', 'DISPONIBLE', ''),
(203, 2, 'SUITE', 'RESERVADA', ''),
(204, 2, 'TRIPLE', 'DISPONIBLE', ''),
(301, 3, 'SUITE', 'RESERVADA', ''),
(302, 3, 'DOBLE', 'NO_DISPONIBLE',
 'Mantenimiento de aire acondicionado'),
(303, 3, 'SIMPLE', 'DISPONIBLE', ''),
(304, 3, 'TRIPLE', 'DISPONIBLE', '');

-- 5. RESERVAS
INSERT IGNORE INTO reservas
(id, dni_pasajero, numero_habitacion,
 fecha_entrada, fecha_salida, estado) VALUES
(501, '40000101', 101, CURRENT_DATE + INTERVAL 0 DAY, CURRENT_DATE + INTERVAL 3 DAY, 'CONFIRMADA'),
(502, '40000102', 102, CURRENT_DATE + INTERVAL 1 DAY, CURRENT_DATE + INTERVAL 5 DAY, 'CONFIRMADA'),
(503, '40000103', 104, CURRENT_DATE + INTERVAL 2 DAY, CURRENT_DATE + INTERVAL 6 DAY, 'CONFIRMADA'),
(504, '40000104', 201, CURRENT_DATE + INTERVAL 3 DAY, CURRENT_DATE + INTERVAL 8 DAY, 'CONFIRMADA'),
(505, '40000105', 203, CURRENT_DATE + INTERVAL 4 DAY, CURRENT_DATE + INTERVAL 7 DAY, 'CONFIRMADA'),
(506, '40000106', 301, CURRENT_DATE + INTERVAL 1 DAY, CURRENT_DATE + INTERVAL 3 DAY, 'CONFIRMADA'),
(507, '40000107', 202, CURRENT_DATE + INTERVAL 5 DAY, CURRENT_DATE + INTERVAL 8 DAY, 'CANCELADA');

-- 6. ESTADIAS FINALIZADAS
INSERT IGNORE INTO estadias
(dni_pasajero, numero_habitacion,
 fecha_check_in, fecha_check_out) VALUES
('40000101', 103, '2026-10-05', '2026-10-08'),
('40000102', 202, '2026-10-12', '2026-10-15'),
('40000103', 204, '2026-10-18', '2026-10-21'),
('40000104', 303, '2026-10-23', '2026-10-26'),
('40000105', 304, '2026-11-01', '2026-11-04'),
('40000108', 103, '2026-11-07', '2026-11-10');

COMMIT;

-- 7. COMPROBAR LOS DATOS
SELECT id, nombre, usuario FROM administradores ORDER BY id;
SELECT id, nombre, usuario FROM recepcionistas ORDER BY id;
SELECT dni, nombre, origen FROM pasajeros ORDER BY nombre;
SELECT * FROM habitaciones ORDER BY numero;
SELECT * FROM reservas ORDER BY fecha_entrada, id;
SELECT * FROM estadias ORDER BY fecha_check_in;