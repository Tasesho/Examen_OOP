-- Inicialización no destructiva para FitCore.
-- Ejecutar en phpMyAdmin sobre el servidor MySQL 192.168.1.9.
-- A diferencia de schema_fitcore.sql, este script no elimina ni inserta datos.

CREATE DATABASE IF NOT EXISTS fitcore_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE fitcore_db;

CREATE TABLE IF NOT EXISTS socio (
    rut             VARCHAR(12)  NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    PRIMARY KEY (rut),
    CONSTRAINT chk_socio_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS suscripcion (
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

CREATE TABLE IF NOT EXISTS plan_solo_gimnasio (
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

CREATE TABLE IF NOT EXISTS plan_con_entrenamiento (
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
