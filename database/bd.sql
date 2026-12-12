-- Sazón Pro · MySQL 8 · corre desde cero: mysql -uroot -p < database/bd.sql
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS sazon_pro CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE sazon_pro;
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS reserva_platos, reservas, clientes, mesas, platos, usuarios;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE usuarios
(
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(30)  NOT NULL UNIQUE,
    password        VARCHAR(200) NOT NULL COMMENT 'hash PBKDF2: iteraciones:sal:hash',
    nombre_completo VARCHAR(100) NOT NULL,
    rol             VARCHAR(10)  NOT NULL CHECK (rol IN ('ADMIN', 'MESERO', 'CONSULTA'))
);
CREATE TABLE clientes
(
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(100) NOT NULL,
    correo    VARCHAR(120) NOT NULL UNIQUE,
    telefono  VARCHAR(10)  NOT NULL CHECK (telefono REGEXP '^0[0-9]{8,9}$'),
    cedula    VARCHAR(10) UNIQUE CHECK (cedula IS NULL OR cedula REGEXP '^[0-9]{10}$'),
    creado_en TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE mesas
(
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero    INT         NOT NULL UNIQUE CHECK (numero > 0),
    capacidad INT         NOT NULL CHECK (capacidad BETWEEN 1 AND 20),
    zona      VARCHAR(40) NOT NULL,
    activo    BOOLEAN     NOT NULL DEFAULT TRUE
);
CREATE TABLE platos
(
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100)   NOT NULL UNIQUE,
    descripcion VARCHAR(400),
    precio      DECIMAL(10, 2) NOT NULL CHECK (precio > 0),
    categoria   VARCHAR(40)    NOT NULL,
    destacado   BOOLEAN        NOT NULL DEFAULT FALSE,
    activo      BOOLEAN        NOT NULL DEFAULT TRUE
);
CREATE TABLE reservas
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo     VARCHAR(12) UNIQUE COMMENT 'RES-<id>, lo asigna el repositorio',
    cliente_id BIGINT      NOT NULL,
    mesa_id    BIGINT      NOT NULL,
    personas   INT         NOT NULL CHECK (personas > 0),
    fecha_hora DATETIME    NOT NULL,
    notas      VARCHAR(500),
    estado     VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE', 'CONFIRMADA', 'COMPLETADA', 'CANCELADA')),
    origen     VARCHAR(10) NOT NULL DEFAULT 'WEB' CHECK (origen IN ('WEB', 'SOAP')),
    CONSTRAINT fk_reserva_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id),
    CONSTRAINT fk_reserva_mesa FOREIGN KEY (mesa_id) REFERENCES mesas (id),
    UNIQUE (mesa_id, fecha_hora),
    INDEX idx_reservas_fecha (fecha_hora)
);
CREATE TABLE reserva_platos
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    reserva_id BIGINT NOT NULL,
    plato_id   BIGINT NOT NULL,
    cantidad   INT    NOT NULL CHECK (cantidad BETWEEN 1 AND 50),
    CONSTRAINT fk_rp_reserva FOREIGN KEY (reserva_id) REFERENCES reservas (id) ON DELETE CASCADE,
    CONSTRAINT fk_rp_plato FOREIGN KEY (plato_id) REFERENCES platos (id),
    UNIQUE (reserva_id, plato_id)
);


INSERT INTO usuarios(username, password, nombre_completo, rol)
VALUES ('admin', '210000:XAP7CSXqy9kmvyYXEA3HuQ==:HhLBkCRYBrAs7iXtwSUNvpcWc/ZIOgyahMVPzWQf6j0=', 'Administrador',
        'ADMIN'),
       ('mesero', '210000:TOhBotjWoMdoQYnhjKFbAA==:j8pTbsuuUG55goE8e3B30/gzv9IeWOyQ2dlqXD8TkIs=', 'Mesero de turno',
        'MESERO'),
       ('carlos', '210000:XdBD791L9vkzp5iGfQJbRw==:mJuYRG9kF5wXR4Bvk0ykUanJ2JDzPVbsZOyGUkUjRc4=', 'Carlos Vera',
        'MESERO'),
       ('ana', '210000:esst/zq7nNRlkMQj5mgP+w==:erec1fO+NdfpPgiFg7itIKIyZdMYOUea8oNgxKMDdZA=', 'Ana Consulta',
        'CONSULTA'),
       ('lucia', '210000:VBU9nZg0SoI8Bhm94JE1kA==:g/1Sh9lfmjwyg6rcnZomAyEjvL5Nvjs9E+dFAdQt3vU=', 'Lucía Gerencia',
        'CONSULTA');
INSERT INTO clientes(nombre, correo, telefono, cedula)
VALUES ('Ana Pérez', 'ana@example.com', '0990000001', '1710034065'),
       ('Juan Mora', 'juan@example.com', '0990000002', '1713175071'),
       ('Pedro Ruiz', 'pedro@example.com', '0990000003', '0602393910'),
       ('Sofía León', 'sofia@example.com', '0990000004', '0102030400'),
       ('Diego Paz', 'diego@example.com', '0990000005', NULL);
INSERT INTO mesas(numero, capacidad, zona)
VALUES (1, 2, 'Salón'),
       (2, 2, 'Salón'),
       (3, 4, 'Terraza'),
       (4, 6, 'Salón'),
       (5, 10, 'Privado VIP');
INSERT INTO platos(nombre, descripcion, precio, categoria, destacado)
VALUES ('Ceviche de camarón', 'Camarón, limón y cebolla morada', 9.50, 'Entradas', TRUE),
       ('Locro de papa', 'Sopa andina con queso y aguacate', 6.50, 'Entradas', FALSE),
       ('Hornado andino', 'Cerdo al horno con mote y llapingachos', 14.50, 'Platos fuertes', TRUE),
       ('Volcán de chocolate', 'Con helado de vainilla', 6.00, 'Postres', FALSE),
       ('Café de altura', 'Café de origen ecuatoriano', 3.00, 'Bebidas', FALSE);
INSERT INTO reservas(codigo, cliente_id, mesa_id, personas, fecha_hora)
SELECT CONCAT('RES-', n), n, n, 2, TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL n + 7 DAY), '19:00:00')
FROM (SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5) t;
INSERT INTO reserva_platos(reserva_id, plato_id, cantidad)
SELECT n, n, 1
FROM (SELECT 1 n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5) t;
