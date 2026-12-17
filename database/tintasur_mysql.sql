-- ============================================================================
-- Base de Datos: TintaSur (DSY1102 - Evaluacion Final Transversal)
-- Motor: MySQL (XAMPP / MariaDB)
-- ============================================================================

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
    estado ENUM('AGENDADA', 'EN_PROCESO', 'FINALIZADA') NOT NULL DEFAULT 'AGENDADA',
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
('19234567-8', 'Matias Silva', '912345678');

INSERT INTO sesion (codigo, rut_cliente, tipo_sesion, descripcion, duracion_minutos, estado, zona_tatuaje, tamano_cm, zona_perforacion, material_joya) VALUES
('SES-0001', '18456789-2', 'TATUAJE', 'Rosa tradicional en negro y gris', 120, 'AGENDADA', 'Antebrazo', 12.50, NULL, NULL),
('SES-0002', '19234567-8', 'PERFORACION', 'Perforacion helix superior', 30, 'EN_PROCESO', NULL, NULL, 'Oreja', 'Titanio');
