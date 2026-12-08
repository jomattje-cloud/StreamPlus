-- =========================================================
--  StreamPlus - Base de datos
--  MySQL / MariaDB de XAMPP: phpMyAdmin > pestaña SQL > pegar y "Continuar".
-- =========================================================
SET NAMES utf8mb4;

DROP DATABASE IF EXISTS stream_plus;
CREATE DATABASE stream_plus CHARACTER SET utf8mb4;
USE stream_plus;

-- Catálogo de plataformas: solo puede haber YouTube (1) o Netflix (2)
CREATE TABLE tipo_suscripcion (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_suscripcion PRIMARY KEY (id_tipo)
);

INSERT INTO tipo_suscripcion (id_tipo, descripcion) VALUES (1, 'YouTube');
INSERT INTO tipo_suscripcion (id_tipo, descripcion) VALUES (2, 'Netflix');

-- Catálogo de estados, en el orden de la ficha
CREATE TABLE estado_suscripcion (
    id_estado    INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_estado_suscripcion PRIMARY KEY (id_estado)
);

INSERT INTO estado_suscripcion (id_estado, descripcion) VALUES (1, 'Pendiente');
INSERT INTO estado_suscripcion (id_estado, descripcion) VALUES (2, 'Activa');
INSERT INTO estado_suscripcion (id_estado, descripcion) VALUES (3, 'Suspendida');
INSERT INTO estado_suscripcion (id_estado, descripcion) VALUES (4, 'Cancelada');

-- Clientes
CREATE TABLE cliente (
    id               INT           NOT NULL AUTO_INCREMENT,
    rut              VARCHAR(12)   NOT NULL,
    nombre_completo  VARCHAR(100)  NOT NULL,
    correo           VARCHAR(100)  NOT NULL,
    telefono         CHAR(9)       NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id),
    CONSTRAINT uq_cliente_rut UNIQUE (rut),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

-- Una sola tabla para YouTube y Netflix; las columnas del otro tipo quedan en NULL:
--   solo YouTube: cantidad_usuarios, acceso_music     solo Netflix: pantallas, calidad
CREATE TABLE suscripcion (
    id                  INT           NOT NULL AUTO_INCREMENT,
    id_cliente          INT           NOT NULL,
    id_tipo             INT           NOT NULL,
    id_estado           INT           NOT NULL,
    codigo              CHAR(8)       NOT NULL,
    nombre_usuario      VARCHAR(100)  NOT NULL,
    correo              VARCHAR(100)  NOT NULL,
    fecha_contratacion  DATE          NOT NULL,
    fecha_vencimiento   DATE          NOT NULL,
    plan_contratado     VARCHAR(30)   NOT NULL,
    cantidad_usuarios   INT           NULL,
    acceso_music        BOOLEAN       NULL,
    pantallas           INT           NULL,
    calidad             VARCHAR(2)    NULL,
    CONSTRAINT pk_suscripcion PRIMARY KEY (id),
    CONSTRAINT fk_suscripcion_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id),
    CONSTRAINT fk_suscripcion_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_suscripcion (id_tipo),
    CONSTRAINT fk_suscripcion_estado FOREIGN KEY (id_estado) REFERENCES estado_suscripcion (id_estado),
    CONSTRAINT uq_suscripcion_codigo UNIQUE (codigo),
    CONSTRAINT ck_suscripcion_codigo CHECK (codigo REGEXP '^SUS[0-9]{5}$'),
    CONSTRAINT ck_suscripcion_usuarios CHECK (cantidad_usuarios BETWEEN 1 AND 6),
    CONSTRAINT ck_suscripcion_pantallas CHECK (pantallas BETWEEN 1 AND 4),
    CONSTRAINT ck_suscripcion_calidad CHECK (calidad IN ('HD', '4K')),
    CONSTRAINT ck_suscripcion_fechas CHECK (fecha_vencimiento >= fecha_contratacion)
);

-- Consultas para practicar (descomenta y ejecuta una a una):
-- SELECT * FROM suscripcion ORDER BY codigo;
-- SELECT s.codigo, c.nombre_completo, t.descripcion FROM suscripcion s
--     JOIN cliente c ON c.id = s.id_cliente JOIN tipo_suscripcion t ON t.id_tipo = s.id_tipo;
-- SELECT id_estado, COUNT(*) AS cantidad FROM suscripcion GROUP BY id_estado;
