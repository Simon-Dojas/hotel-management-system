-- MySQL 8.4 | Solo para una base Hotel vacía o nueva. Ejecutar una vez con la aplicación cerrada.
-- Cuentas de demostración: simon / Admin123! | martina / Recep123! | 40000108 / Pasajero123!
CREATE DATABASE IF NOT EXISTS Hotel;

-- DATOS DE PRUEBA - SISTEMA HOTEL
USE Hotel;

CREATE TABLE IF NOT EXISTS administradores (
    id INT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    usuario VARCHAR(100) NOT NULL UNIQUE,
    contrasenia VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS recepcionistas (
id INT PRIMARY KEY,
nombre VARCHAR(100) NOT NULL,
usuario VARCHAR(100) NOT NULL,
contrasenia VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS pasajeros (
    dni VARCHAR(25) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    origen VARCHAR(100),
    domicilio_origen VARCHAR(200),
    clave VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS habitaciones (
    numero INT PRIMARY KEY,
    piso INT NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    motivo_no_disponible VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS reservas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dni_pasajero VARCHAR(25) NOT NULL,
    numero_habitacion INT NOT NULL,
    fecha_entrada DATE NOT NULL,
    fecha_salida DATE NOT NULL,
    estado VARCHAR(30) NOT NULL,

    FOREIGN KEY (dni_pasajero)
        REFERENCES pasajeros(dni),

    FOREIGN KEY (numero_habitacion)
        REFERENCES habitaciones(numero)
);

CREATE TABLE IF NOT EXISTS estadias (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dni_pasajero VARCHAR(25) NOT NULL,
    numero_habitacion INT NOT NULL,
    fecha_check_in DATE NOT NULL,
    fecha_check_out DATE,
    id_reserva INT UNIQUE,
    CONSTRAINT fk_estadia_reserva FOREIGN KEY (id_reserva) REFERENCES reservas(id),

    UNIQUE (
        dni_pasajero,
        numero_habitacion,
        fecha_check_in
    ),

    FOREIGN KEY (dni_pasajero)
        REFERENCES pasajeros(dni),

    FOREIGN KEY (numero_habitacion)
        REFERENCES habitaciones(numero)
);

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
(dni, nombre, origen, domicilio_origen, clave) VALUES
('40000101', 'Juan Perez', 'Mar del Plata', 'Colon 1250', 'pbkdf2-sha256$600000$CUOq/ZKaolD403PFMLwzFQ$ROI1SEML09FtC6fvZ6agLyWQvceRlRjpC5rB+tFdkgI'),
('40000102', 'Camila Torres', 'Balcarce', 'Calle 18 640', 'pbkdf2-sha256$600000$Ikzf/wNwT6Sp/00YdAt6Fw$3KCxExHjdBsnLmxlQyv+5wEQ1Hrv2m45db+hXwjGfwc'),
('40000103', 'Mateo Gonzalez', 'Buenos Aires', 'Santa Fe 2100', 'pbkdf2-sha256$600000$bXdMa2S00bQjT1nNQy3e8g$d/FBvoPaFtlMW5KJIffr9dGIocg7SR3Gg8HNc706Cf0'),
('40000104', 'Sofia Martinez', 'La Plata', 'Diagonal 74 850', 'pbkdf2-sha256$600000$4buNOku2ymIuq3xAk1p+AQ$9swI5kba7Vc9ODyMHkNH02m3/dTV7peUuuRjLPMmpF8'),
('40000105', 'Lucas Fernandez', 'Tandil', 'San Martin 520', 'pbkdf2-sha256$600000$q5JxA6Eng5YdY6x+rMeH/w$y28dMqEkXPw5A4jJCSHXkOjK1iCPBsU+fEh61sV73HU'),
('40000106', 'Valeria Romero', 'Necochea', 'Av. 59 1440', 'pbkdf2-sha256$600000$oK5/NYbsWdAEv0WOkVP4yg$MBb1bpm3C4BPSkPHA1ItQ0fFh5JdmcaU83uPPFzW+Jk'),
('40000107', 'Nicolas Diaz', 'Olavarria', 'Rivadavia 330', 'pbkdf2-sha256$600000$rWptmTbgk97zmT6osLOJUQ$42mDch+Sx3vzvnpQNBLilvYxz4gjpaCOrTXQNpE3G9M'),
('40000108', 'Agustina Silva', 'Miramar', 'Calle 21 715', 'pbkdf2-sha256$600000$4858J/bID6bGPjVvSk0lcQ$sIUWoLhKx9+KKjKflBEEbCut87NbCBoFgTUMiIM4R+k');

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
(304, 3, 'TRIPLE', 'NO_DISPONIBLE', '');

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
(507, '40000107', 202, CURRENT_DATE + INTERVAL 5 DAY, CURRENT_DATE + INTERVAL 8 DAY, 'CANCELADA'),
(508, '40000108', 304, CURRENT_DATE - INTERVAL 1 DAY, CURRENT_DATE + INTERVAL 2 DAY, 'CONFIRMADA');

-- 6. ESTADIA ACTIVA Y ESTADIAS FINALIZADAS
INSERT IGNORE INTO estadias
(id, dni_pasajero, numero_habitacion, fecha_check_in, fecha_check_out, id_reserva)
VALUES (601, '40000108', 304, CURRENT_DATE - INTERVAL 1 DAY, NULL, 508);

INSERT IGNORE INTO estadias
(dni_pasajero, numero_habitacion,
 fecha_check_in, fecha_check_out) VALUES
('40000101', 103, CURRENT_DATE - INTERVAL 60 DAY, CURRENT_DATE - INTERVAL 55 DAY),
('40000102', 202, CURRENT_DATE - INTERVAL 50 DAY, CURRENT_DATE - INTERVAL 45 DAY),
('40000103', 204, CURRENT_DATE - INTERVAL 40 DAY, CURRENT_DATE - INTERVAL 35 DAY),
('40000104', 303, CURRENT_DATE - INTERVAL 30 DAY, CURRENT_DATE - INTERVAL 25 DAY),
('40000105', 304, CURRENT_DATE - INTERVAL 20 DAY, CURRENT_DATE - INTERVAL 15 DAY),
('40000108', 103, CURRENT_DATE - INTERVAL 10 DAY, CURRENT_DATE - INTERVAL 5 DAY);

COMMIT;

-- 7. COMPROBAR LOS DATOS
SELECT id, nombre, usuario FROM administradores ORDER BY id;
SELECT id, nombre, usuario FROM recepcionistas ORDER BY id;
SELECT dni, nombre, origen FROM pasajeros ORDER BY nombre;
SELECT * FROM habitaciones ORDER BY numero;
SELECT * FROM reservas ORDER BY fecha_entrada, id;
SELECT * FROM estadias ORDER BY fecha_check_in;