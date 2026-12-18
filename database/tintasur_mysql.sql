CREATE DATABASE IF NOT EXISTS tintasur_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE tintasur_db;

CREATE TABLE IF NOT EXISTS cliente (
    rut VARCHAR(12) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    PRIMARY KEY (rut)
);

CREATE TABLE IF NOT EXISTS sesion (
    codigo VARCHAR(8) NOT NULL,
    rut_cliente VARCHAR(12) NOT NULL,
    tipo_sesion ENUM('TATUAJE', 'PERFORACION') NOT NULL,
    descripcion VARCHAR(200) NOT NULL,
    duracion_minutos INT NOT NULL,
    estado ENUM('AGENDADA', 'EN_PROCESO', 'FINALIZADA', 'CANCELADA') NOT NULL DEFAULT 'AGENDADA',
    zona_tatuaje VARCHAR(40) NULL,
    tamano_cm DECIMAL(5,2) NULL,
    zona_perforacion VARCHAR(40) NULL,
    material_joya VARCHAR(40) NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_sesion_cliente
        FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

INSERT INTO cliente (rut, nombre_completo, telefono) VALUES
('18456789-2', 'Camila Rojas', '987654321'),
('19234567-8', 'Matias Silva', '912345678'),
('17345678-K', 'Valentina Soto', '923456789'),
('20123456-5', 'Benjamin Fuentes', '934567890'),
('16789012-3', 'Javiera Munoz', '945678901');

INSERT INTO sesion (codigo, rut_cliente, tipo_sesion, descripcion, duracion_minutos, estado,
                    zona_tatuaje, tamano_cm, zona_perforacion, material_joya) VALUES
('SES-0001', '18456789-2', 'TATUAJE', 'Rosa tradicional en negro y gris', 120, 'AGENDADA', 'Antebrazo', 12.50, NULL, NULL),
('SES-0002', '19234567-8', 'PERFORACION', 'Perforacion helix superior', 30, 'EN_PROCESO', NULL, NULL, 'Oreja', 'Titanio'),
('SES-0003', '17345678-K', 'TATUAJE', 'Dragon minimalista', 180, 'EN_PROCESO', 'Espalda', 30.00, NULL, NULL),
('SES-0004', '20123456-5', 'PERFORACION', 'Septum clasico', 25, 'AGENDADA', NULL, NULL, 'Nariz', 'Acero quirurgico'),
('SES-0005', '16789012-3', 'TATUAJE', 'Frase en caligrafia', 45, 'FINALIZADA', 'Brazo', 8.00, NULL, NULL),
('SES-0006', '18456789-2', 'PERFORACION', 'Ombligo con joya pequena', 30, 'FINALIZADA', NULL, NULL, 'Ombligo', 'Oro 14k'),
('SES-0007', '17345678-K', 'TATUAJE', 'Luna y estrellas', 60, 'CANCELADA', 'Cuello', 6.50, NULL, NULL),
('SES-0008', '19234567-8', 'TATUAJE', 'Mandala geometrico', 240, 'AGENDADA', 'Pierna', 25.00, NULL, NULL);
