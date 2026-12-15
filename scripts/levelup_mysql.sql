DROP DATABASE IF EXISTS levelup;
CREATE DATABASE levelup CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE levelup;

CREATE TABLE cliente (
    rut       VARCHAR(10)  NOT NULL PRIMARY KEY,
    nombre    VARCHAR(100) NOT NULL,
    telefono  CHAR(9)      NOT NULL
) ENGINE=InnoDB;

CREATE TABLE articulo (
    codigo         CHAR(7)      NOT NULL PRIMARY KEY,
    tipo           VARCHAR(15)  NOT NULL,   -- 'Videojuego' o 'Juego de mesa'
    titulo         VARCHAR(100) NOT NULL,
    anio           INT          NOT NULL,
    dias           INT          NOT NULL,
    estado         VARCHAR(15)  NOT NULL,   -- RESERVADO, RETIRADO o DEVUELTO
    rut_cliente    VARCHAR(10)  NOT NULL,
    plataforma     VARCHAR(20)  NULL,       -- solo videojuego
    clasificacion  VARCHAR(15)  NULL,       -- solo videojuego
    jugadores      INT          NULL,       -- solo juego de mesa
    duracion       INT          NULL,       -- solo juego de mesa
    CONSTRAINT fk_articulo_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut)
) ENGINE=InnoDB;leveluplevelupmysqlmysqllevelupleveluplevelupcliente