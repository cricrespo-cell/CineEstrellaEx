-- CineEstrellaEx — esquema inicial para Laragon MySQL
-- Ejecutar una vez desde HeidiSQL o la consola de MySQL de Laragon.
-- El script no elimina bases ni tablas existentes.

CREATE DATABASE IF NOT EXISTS cineestrellaex
    CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE cineestrellaex;

CREATE TABLE IF NOT EXISTS cliente (
    rut             VARCHAR(15)  NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    correo          VARCHAR(150) NOT NULL,
    PRIMARY KEY (rut)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS entrada_cine (
    codigo      CHAR(6)     NOT NULL,
    rut_cliente VARCHAR(15) NOT NULL,
    tipo        VARCHAR(20) NOT NULL,
    pelicula    VARCHAR(40) NOT NULL,
    sala        VARCHAR(10) NOT NULL,
    horario     VARCHAR(20) NOT NULL,
    formato     VARCHAR(5)  NULL,
    idioma      VARCHAR(20) NULL,
    tipo_butaca VARCHAR(20) NULL,
    combo       VARCHAR(30) NULL,
    estado      VARCHAR(20) NOT NULL DEFAULT 'Reservada',
    PRIMARY KEY (codigo),
    CONSTRAINT fk_entrada_cliente
        FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_codigo_butaca
        CHECK (codigo REGEXP '^S[1-3]-[A-J](0[1-9]|1[0-9]|20)$'),
    CONSTRAINT ck_entrada_tipo
        CHECK (tipo IN ('Tradicional', 'VIP')),
    CONSTRAINT ck_entrada_sala
        CHECK (sala IN ('Sala 1', 'Sala 2', 'Sala 3')),
    CONSTRAINT ck_entrada_horario
        CHECK (horario IN ('Diurno', 'Vespertino', 'Nocturno')),
    CONSTRAINT ck_entrada_estado
        CHECK (estado IN ('Reservada', 'Pagada', 'Utilizada')),
    CONSTRAINT ck_entrada_opciones
        CHECK (
            (tipo = 'Tradicional'
                AND formato IN ('2D', '3D')
                AND idioma IN ('Doblada', 'Subtitulada')
                AND tipo_butaca IS NULL AND combo IS NULL)
            OR
            (tipo = 'VIP'
                AND tipo_butaca IN ('Reclinable', 'Sofá doble')
                AND combo IN ('Sin combo', 'Cabritas + Bebida', 'Nachos + Bebida')
                AND formato IS NULL AND idioma IS NULL)
        )
) ENGINE=InnoDB;

-- La aplicación controla 20 entradas Tradicionales y 8 VIP sin estado Utilizada.