-- Script de base de datos para Gimnasio Griego (Normalizado en 3FN)
DROP DATABASE IF EXISTS gimnasio_griego;
CREATE DATABASE gimnasio_griego CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gimnasio_griego;

-- Catálogo de planes: evita repetir texto en la tabla principal (3FN)
CREATE TABLE tipo_plan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

INSERT INTO tipo_plan (id, nombre) VALUES
(1, 'Musculación'),
(2, 'Clases Grupales');

-- Tabla padre (Supertipo): guarda los datos comunes de todos los socios
CREATE TABLE socio (
    id INT AUTO_INCREMENT PRIMARY KEY,
    plan_id INT NOT NULL,
    rut VARCHAR(15) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    edad INT NOT NULL,
    cuota_mensual DOUBLE NOT NULL,
    CONSTRAINT fk_socio_plan FOREIGN KEY (plan_id) REFERENCES tipo_plan(id),
    CONSTRAINT chk_socio_edad CHECK (edad BETWEEN 14 AND 95),
    CONSTRAINT chk_socio_cuota CHECK (cuota_mensual > 0)
);

-- Tabla hija 1 (Subtipo): datos exclusivos de musculación (relación 1:1)
-- ON DELETE CASCADE elimina esta fila automáticamente al borrar el socio padre
CREATE TABLE socio_musculacion (
    socio_id INT PRIMARY KEY,
    objetivo VARCHAR(60) NOT NULL,
    entrenador_personal BOOLEAN NOT NULL,
    CONSTRAINT fk_musc_socio FOREIGN KEY (socio_id) REFERENCES socio(id) ON DELETE CASCADE
);

-- Tabla hija 2 (Subtipo): datos exclusivos de clases grupales (relación 1:1)
CREATE TABLE socio_clases (
    socio_id INT PRIMARY KEY,
    disciplina VARCHAR(60) NOT NULL,
    clases_semanales INT NOT NULL,
    CONSTRAINT fk_clases_socio FOREIGN KEY (socio_id) REFERENCES socio(id) ON DELETE CASCADE,
    CONSTRAINT chk_clases_cantidad CHECK (clases_semanales BETWEEN 1 AND 14)
);
