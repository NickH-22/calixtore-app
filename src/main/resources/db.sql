CREATE DATABASE IF NOT EXISTS calixtore_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE calixtore_db;

SET NAMES utf8mb4;

CREATE TABLE Rol (
    id_rol INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    descripcion VARCHAR(255) NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_rol),
    UNIQUE KEY uk_rol_nombre (nombre)
) ENGINE=InnoDB;

CREATE TABLE Usuario (
    id_usuario INT NOT NULL AUTO_INCREMENT,
    id_rol INT NOT NULL,
    nombre_usuario VARCHAR(50) NOT NULL,
    clave VARCHAR(255) NOT NULL,
    nombre_completo VARCHAR(150) NOT NULL,
    correo VARCHAR(150) NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_usuario),
    UNIQUE KEY uk_usuario_nombre (nombre_usuario),
    UNIQUE KEY uk_usuario_correo (correo),
    KEY idx_usuario_rol (id_rol),
    CONSTRAINT fk_usuario_rol FOREIGN KEY (id_rol) REFERENCES Rol(id_rol)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE Formato (
    id_formato INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    descripcion VARCHAR(255) NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_formato),
    UNIQUE KEY uk_formato_nombre (nombre)
) ENGINE=InnoDB;

CREATE TABLE Franquicia (
    id_franquicia INT NOT NULL AUTO_INCREMENT,
    id_formato INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255) NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_franquicia),
    UNIQUE KEY uk_franquicia_formato_nombre (id_formato, nombre),
    KEY idx_franquicia_nombre (nombre),
    CONSTRAINT fk_franquicia_formato FOREIGN KEY (id_formato) REFERENCES Formato(id_formato)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE Marca (
    id_marca INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255) NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_marca),
    UNIQUE KEY uk_marca_nombre (nombre)
) ENGINE=InnoDB;

CREATE TABLE Linea (
    id_linea INT NOT NULL AUTO_INCREMENT,
    id_marca INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255) NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_linea),
    UNIQUE KEY uk_linea_marca_nombre (id_marca, nombre),
    KEY idx_linea_nombre (nombre),
    CONSTRAINT fk_linea_marca FOREIGN KEY (id_marca) REFERENCES Marca(id_marca)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE Metodo_Pago (
    id_metodo_pago INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL,
    descripcion VARCHAR(255) NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_metodo_pago),
    UNIQUE KEY uk_metodo_pago_nombre (nombre)
) ENGINE=InnoDB;

CREATE TABLE Cliente (
    id_cliente INT NOT NULL AUTO_INCREMENT,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    documento_identidad VARCHAR(20) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    correo VARCHAR(150) NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_cliente),
    UNIQUE KEY uk_cliente_documento (documento_identidad),
    UNIQUE KEY uk_cliente_correo (correo),
    KEY idx_cliente_nombre (nombres, apellidos)
) ENGINE=InnoDB;

CREATE TABLE Figura (
    id_figura INT NOT NULL AUTO_INCREMENT,
    id_franquicia INT NOT NULL,
    id_linea INT NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    personaje VARCHAR(150) NOT NULL,
    escala VARCHAR(20) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    stock_actual INT NOT NULL DEFAULT 0,
    imagen_url TEXT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    version INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id_figura),
    UNIQUE KEY uk_figura_franquicia_linea_nombre (id_franquicia, id_linea, nombre),
    KEY idx_figura_nombre (nombre),
    KEY idx_figura_personaje (personaje),
    KEY idx_figura_franquicia (id_franquicia),
    KEY idx_figura_linea (id_linea),
    CONSTRAINT ck_figura_precio CHECK (precio >= 0),
    CONSTRAINT ck_figura_stock CHECK (stock_actual >= 0),
    CONSTRAINT fk_figura_franquicia FOREIGN KEY (id_franquicia) REFERENCES Franquicia(id_franquicia)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_figura_linea FOREIGN KEY (id_linea) REFERENCES Linea(id_linea)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE Movimiento_Inventario (
    id_movimiento INT NOT NULL AUTO_INCREMENT,
    id_figura INT NOT NULL,
    id_usuario INT NOT NULL,
    tipo_movimiento ENUM('INGRESO','SALIDA','AJUSTE') NOT NULL,
    cantidad INT NOT NULL,
    observacion VARCHAR(255) NULL,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_movimiento),
    KEY idx_movimiento_figura_fecha (id_figura, fecha),
    KEY idx_movimiento_usuario (id_usuario),
    CONSTRAINT ck_movimiento_cantidad CHECK (cantidad > 0),
    CONSTRAINT fk_movimiento_figura FOREIGN KEY (id_figura) REFERENCES Figura(id_figura)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_movimiento_usuario FOREIGN KEY (id_usuario) REFERENCES Usuario(id_usuario)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE Venta (
    id_venta INT NOT NULL AUTO_INCREMENT,
    id_cliente INT NOT NULL,
    id_usuario INT NOT NULL,
    id_metodo_pago INT NOT NULL,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    subtotal DECIMAL(10,2) NOT NULL,
    descuento DECIMAL(10,2) NOT NULL DEFAULT 0,
    total DECIMAL(10,2) NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_venta),
    KEY idx_venta_cliente_fecha (id_cliente, fecha),
    KEY idx_venta_usuario (id_usuario),
    KEY idx_venta_metodo_pago (id_metodo_pago),
    CONSTRAINT ck_venta_totales CHECK (subtotal >= 0 AND descuento >= 0 AND total >= 0),
    CONSTRAINT fk_venta_cliente FOREIGN KEY (id_cliente) REFERENCES Cliente(id_cliente)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_venta_usuario FOREIGN KEY (id_usuario) REFERENCES Usuario(id_usuario)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_venta_metodo_pago FOREIGN KEY (id_metodo_pago) REFERENCES Metodo_Pago(id_metodo_pago)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE Detalle_Venta (
    id_detalle_venta INT NOT NULL AUTO_INCREMENT,
    id_venta INT NOT NULL,
    id_figura INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    descuento DECIMAL(10,2) NOT NULL DEFAULT 0,
    subtotal DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_detalle_venta),
    UNIQUE KEY uk_detalle_venta_figura (id_venta, id_figura),
    KEY idx_detalle_figura (id_figura),
    CONSTRAINT ck_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_detalle_montos CHECK (precio_unitario >= 0 AND descuento >= 0 AND subtotal >= 0),
    CONSTRAINT fk_detalle_venta FOREIGN KEY (id_venta) REFERENCES Venta(id_venta)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_detalle_figura FOREIGN KEY (id_figura) REFERENCES Figura(id_figura)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

USE calixtore_db;

INSERT INTO Rol (nombre, descripcion) VALUES
('ADMIN', 'Administración completa'),
('VENDEDOR', 'Ventas e inventario'),
('ALMACEN', 'Control de inventario');

INSERT INTO Usuario (id_rol, nombre_usuario, clave, nombre_completo, correo) VALUES
(1, 'admin', '{bcrypt}$2a$10$2PNbOxuB9npyXDqVF315/evNNiNBR1G9uzEBpA1nbyx7PW17WfI2W', 'Administrador Calixtore', 'admin@calixtore.pe'),
(2, 'vendedor1', '{bcrypt}$2a$10$mJzTlLOm1deI5hmzuyp6v.8QwXYizDZPV6aPlTrinuXLh4HnD6f/u', 'Lucía Paredes', 'lucia@calixtore.pe'),
(3, 'almacen1', '{bcrypt}$2a$10$zLGWewAAVboplc1xyDYGmeS0x/wBfu0s7Qc1GZ7vsMOQBg5dtfQHK', 'Marco Salazar', 'marco@calixtore.pe');

INSERT INTO Formato (nombre, descripcion) VALUES
('Anime', 'Figuras de series anime'),
('Manga', 'Figuras de obras manga'),
('Videojuegos', 'Figuras de videojuegos');

INSERT INTO Marca (nombre, descripcion) VALUES
('Good Smile Company', 'Fabricante japonés de figuras'),
('Bandai Spirits', 'Fabricante de figuras y coleccionables'),
('Kotobukiya', 'Fabricante de figuras escala');

INSERT INTO Linea (id_marca, nombre, descripcion) VALUES
(1, 'Nendoroid', 'Figuras chibi articuladas'),
(1, 'Pop Up Parade', 'Figuras de tamaño estándar'),
(2, 'S.H.Figuarts', 'Figuras articuladas de personajes'),
(2, 'Figuarts Mini', 'Figuras compactas articuladas'),
(3, 'ARTFX J', 'Figuras escala de personajes');

INSERT INTO Franquicia (id_formato, nombre, descripcion) VALUES
(1, 'Demon Slayer', 'Kimetsu no Yaiba'),
(1, 'Jujutsu Kaisen', 'Serie de acción sobrenatural'),
(2, 'One Piece', 'Piratas y aventuras'),
(3, 'The Legend of Zelda', 'Aventuras de Hyrule');

INSERT INTO Metodo_Pago (nombre, descripcion) VALUES
('EFECTIVO', 'Pago en efectivo'),
('YAPE', 'Pago móvil Yape'),
('PLIN', 'Pago móvil Plin'),
('TARJETA', 'Tarjeta de crédito o débito');

INSERT INTO Cliente (nombres, apellidos, documento_identidad, direccion, telefono, correo) VALUES
('Carlos', 'Huaman Quispe', '71823456', 'Av. Perú 123, Lima', '987654321', 'carlos@example.com'),
('María', 'Torres Rojas', '45678912', 'Jr. Los Olivos 456, Lima', '912345678', 'maria@example.com'),
('José', 'Ramos Vega', '10293847', 'Calle Arequipa 789, Lima', '923456789', 'jose@example.com');

INSERT INTO Figura (id_franquicia, id_linea, nombre, personaje, escala, precio, stock_actual, imagen_url) VALUES
(1, 1, 'Tanjiro Kamado Nendoroid', 'Tanjiro Kamado', '1/8', 229.90, 8, '/images/tanjiro-nendoroid.svg'),
(2, 2, 'Gojo Satoru Pop Up Parade', 'Satoru Gojo', '1/7', 189.90, 5, '/images/gojo-popup.svg'),
(3, 3, 'Monkey D. Luffy S.H.Figuarts', 'Monkey D. Luffy', '1/12', 299.90, 3, '/images/luffy-shf.svg'),
(4, 5, 'Link ARTFX J', 'Link', '1/7', 459.90, 2, '/images/link-artfxj.svg');

INSERT INTO Movimiento_Inventario (id_figura, id_usuario, tipo_movimiento, cantidad, observacion) VALUES
(1, 3, 'INGRESO', 8, 'Ingreso inicial de stock'),
(2, 3, 'INGRESO', 5, 'Ingreso inicial de stock'),
(3, 3, 'INGRESO', 3, 'Ingreso inicial de stock'),
(4, 3, 'INGRESO', 2, 'Ingreso inicial de stock');
