-- ============================================================================
-- Base de datos: fitcore_db (MySQL 8+ / MariaDB - XAMPP)
-- Proyecto: FitCore 24/7 (DSY1102 - Evaluación Final Transversal)
-- Autores: Benjamin Vasquez, Juan Chavez, Alan Apablaza
-- ============================================================================

CREATE DATABASE IF NOT EXISTS fitcore_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE fitcore_db;

DROP TABLE IF EXISTS plan_con_entrenamiento;
DROP TABLE IF EXISTS plan_solo_gimnasio;
DROP TABLE IF EXISTS suscripcion;
DROP TABLE IF EXISTS socio;

-- 1. Entidad relacionada: Socio (C4)
CREATE TABLE socio (
    rut             VARCHAR(12)  NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    PRIMARY KEY (rut),
    CONSTRAINT chk_socio_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
) ENGINE=InnoDB;

-- 2. Entidad principal abstracta: Suscripcion (C1, C5, C6)
CREATE TABLE suscripcion (
    id              INT          NOT NULL AUTO_INCREMENT,
    codigo          CHAR(8)      NOT NULL,
    rut_socio       VARCHAR(12)  NOT NULL,
    tipo_plan       ENUM('SOLO_GIMNASIO', 'CON_ENTRENAMIENTO') NOT NULL,
    duracion_meses  TINYINT      NOT NULL,
    modalidad_pago  ENUM('CONTADO', 'DEBITO_TRANSFERENCIA', 'CREDITO') NOT NULL,
    estado          ENUM('PENDIENTE', 'ACTIVA', 'FINALIZADA') NOT NULL DEFAULT 'PENDIENTE',
    PRIMARY KEY (id),
    UNIQUE KEY uk_suscripcion_codigo (codigo),
    CONSTRAINT fk_suscripcion_socio
        FOREIGN KEY (rut_socio) REFERENCES socio(rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_suscripcion_codigo CHECK (codigo REGEXP '^PSG-[0-9]{4}$'),
    CONSTRAINT chk_suscripcion_duracion CHECK (duracion_meses BETWEEN 1 AND 12)
) ENGINE=InnoDB;

-- 3. Subtipo 1: PlanSoloGimnasio (C1)
CREATE TABLE plan_solo_gimnasio (
    id_suscripcion  INT     NOT NULL,
    zona_acceso     ENUM('CARDIO', 'PESAS', 'COMPLETA') NOT NULL,
    pases_invitado  TINYINT NOT NULL,
    PRIMARY KEY (id_suscripcion),
    CONSTRAINT fk_psg_suscripcion
        FOREIGN KEY (id_suscripcion) REFERENCES suscripcion(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_psg_pases CHECK (pases_invitado BETWEEN 0 AND 4)
) ENGINE=InnoDB;

-- 4. Subtipo 2: PlanConEntrenamiento (C1)
CREATE TABLE plan_con_entrenamiento (
    id_suscripcion     INT     NOT NULL,
    sesiones_semanales TINYINT NOT NULL,
    especialidad       ENUM('FUERZA', 'FUNCIONAL', 'REHABILITACION') NOT NULL,
    PRIMARY KEY (id_suscripcion),
    CONSTRAINT fk_pce_suscripcion
        FOREIGN KEY (id_suscripcion) REFERENCES suscripcion(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_pce_sesiones CHECK (sesiones_semanales BETWEEN 1 AND 6)
) ENGINE=InnoDB;

-- ============================================================================
-- Datos ficticios iniciales de demostración (C8)
-- ============================================================================
INSERT INTO socio (rut, nombre_completo, telefono) VALUES
    ('18456321-5', 'Camila Soto Rojas', '987654321'),
    ('19876543-0', 'Matias Contreras Silva', '912345678'),
    ('15234890-8', 'Valentina Muñoz Paredes', '956781234');

INSERT INTO suscripcion (codigo, rut_socio, tipo_plan, duracion_meses, modalidad_pago, estado) VALUES
    ('PSG-0001', '18456321-5', 'SOLO_GIMNASIO', 6, 'CONTADO', 'ACTIVA'),
    ('PSG-0002', '19876543-0', 'CON_ENTRENAMIENTO', 3, 'DEBITO_TRANSFERENCIA', 'PENDIENTE'),
    ('PSG-0003', '18456321-5', 'CON_ENTRENAMIENTO', 12, 'CREDITO', 'ACTIVA'),
    ('PSG-0004', '15234890-8', 'SOLO_GIMNASIO', 1, 'DEBITO_TRANSFERENCIA', 'FINALIZADA');

INSERT INTO plan_solo_gimnasio (id_suscripcion, zona_acceso, pases_invitado) VALUES
    (1, 'COMPLETA', 2),
    (4, 'CARDIO', 0);

INSERT INTO plan_con_entrenamiento (id_suscripcion, sesiones_semanales, especialidad) VALUES
    (2, 3, 'FUERZA'),
    (3, 4, 'REHABILITACION');
