-- =====================================================================
--  Veterinaria Patitas - Script de base de datos (MySQL 8 / Laragon)
--  Ejecutar completo en HeidiSQL (Laragon > Base de datos) o en MySQL Workbench.
--
--  Modelo: la herencia Mascota -> Perro / Gato / Exotico se guarda con
--  "una tabla por subclase" (class table inheritance):
--    - mascota  : datos comunes a todas las mascotas
--    - perro    : solo datos propios de perro    (PK = FK a mascota)
--    - gato     : solo datos propios de gato     (PK = FK a mascota)
--    - exotico  : solo datos propios de exótico  (PK = FK a mascota)
--  Así no hay columnas vacías ni datos repetidos (3FN).
-- =====================================================================

DROP DATABASE IF EXISTS veterinaria_db;
CREATE DATABASE veterinaria_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;
USE veterinaria_db;

-- ---------------------------------------------------------------------
-- DUENIO: tutor responsable de una o más mascotas (relación 1 a N)
-- ---------------------------------------------------------------------
CREATE TABLE duenio (
    id        INT          NOT NULL AUTO_INCREMENT,
    rut       VARCHAR(12)  NOT NULL,
    nombre    VARCHAR(80)  NOT NULL,
    telefono  VARCHAR(15)  NOT NULL,
    email     VARCHAR(100) NULL,
    CONSTRAINT pk_duenio PRIMARY KEY (id),
    CONSTRAINT uq_duenio_rut UNIQUE (rut)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- MASCOTA: superclase (datos comunes)
-- ---------------------------------------------------------------------
CREATE TABLE mascota (
    id                INT          NOT NULL AUTO_INCREMENT,
    nombre            VARCHAR(50)  NOT NULL,
    fecha_nacimiento  DATE         NOT NULL,
    peso              DECIMAL(5,2) NOT NULL,
    tipo              VARCHAR(10)  NOT NULL,
    duenio_id         INT          NOT NULL,
    CONSTRAINT pk_mascota PRIMARY KEY (id),
    CONSTRAINT ck_mascota_peso CHECK (peso > 0),
    CONSTRAINT ck_mascota_tipo CHECK (tipo IN ('PERRO', 'GATO', 'EXOTICO')),
    CONSTRAINT fk_mascota_duenio FOREIGN KEY (duenio_id)
        REFERENCES duenio (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT          -- no se puede borrar un dueño con mascotas
) ENGINE = InnoDB;

CREATE INDEX ix_mascota_duenio ON mascota (duenio_id);

-- ---------------------------------------------------------------------
-- Subclases: su PK es a la vez FK hacia mascota (relación 1 a 1)
-- ON DELETE CASCADE: al borrar la mascota se borra su fila de subtipo
-- ---------------------------------------------------------------------
CREATE TABLE perro (
    mascota_id  INT          NOT NULL,
    raza        VARCHAR(50)  NOT NULL,
    tamanio     VARCHAR(10)  NOT NULL,
    CONSTRAINT pk_perro PRIMARY KEY (mascota_id),
    CONSTRAINT ck_perro_tamanio CHECK (tamanio IN ('PEQUENO', 'MEDIANO', 'GRANDE')),
    CONSTRAINT fk_perro_mascota FOREIGN KEY (mascota_id)
        REFERENCES mascota (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE gato (
    mascota_id   INT      NOT NULL,
    es_interior  BOOLEAN  NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_gato PRIMARY KEY (mascota_id),
    CONSTRAINT fk_gato_mascota FOREIGN KEY (mascota_id)
        REFERENCES mascota (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE exotico (
    mascota_id        INT          NOT NULL,
    especie           VARCHAR(50)  NOT NULL,
    requiere_permiso  BOOLEAN      NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_exotico PRIMARY KEY (mascota_id),
    CONSTRAINT fk_exotico_mascota FOREIGN KEY (mascota_id)
        REFERENCES mascota (id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- =====================================================================
--  Datos de prueba (RUT con dígito verificador válido)
-- =====================================================================
INSERT INTO duenio (rut, nombre, telefono, email) VALUES
    ('12345678-5', 'Camila Rojas',    '+56911112222', 'camila.rojas@correo.cl'),
    ('15678432-K', 'Matías González', '+56922223333', NULL),
    ('18765432-7', 'Valentina Muñoz', '+56933334444', 'vale.munoz@correo.cl'),
    ('20123456-5', 'Diego Fuentes',   '+56944445555', 'diego.fuentes@correo.cl');

INSERT INTO mascota (nombre, fecha_nacimiento, peso, tipo, duenio_id) VALUES
    ('Toby',    '2019-04-12', 28.50, 'PERRO',   1),   -- id 1
    ('Luna',    '2022-08-03',  6.20, 'PERRO',   2),   -- id 2
    ('Mishi',   '2021-01-20',  4.10, 'GATO',    1),   -- id 3
    ('Garfield','2018-11-05',  6.80, 'GATO',    3),   -- id 4
    ('Copito',  '2023-02-14',  1.90, 'EXOTICO', 4),   -- id 5
    ('Kiwi',    '2020-06-30',  0.35, 'EXOTICO', 3),   -- id 6
    ('Rocky',   '2024-03-09', 15.00, 'PERRO',   4);   -- id 7

INSERT INTO perro (mascota_id, raza, tamanio) VALUES
    (1, 'Labrador',        'GRANDE'),
    (2, 'Poodle',          'PEQUENO'),
    (7, 'Quiltro mestizo', 'MEDIANO');

INSERT INTO gato (mascota_id, es_interior) VALUES
    (3, TRUE),
    (4, FALSE);

INSERT INTO exotico (mascota_id, especie, requiere_permiso) VALUES
    (5, 'Conejo', FALSE),
    (6, 'Loro',   TRUE);

-- Consulta de verificación: debe mostrar 7 mascotas con su dueño y su subtipo
SELECT m.id, m.nombre, m.tipo, d.nombre AS duenio,
       p.raza, p.tamanio, g.es_interior, e.especie, e.requiere_permiso
FROM mascota m
JOIN duenio d       ON d.id = m.duenio_id
LEFT JOIN perro p   ON p.mascota_id = m.id
LEFT JOIN gato g    ON g.mascota_id = m.id
LEFT JOIN exotico e ON e.mascota_id = m.id
ORDER BY m.id;
