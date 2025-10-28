
-- Script de creación de base de datos para Tienda Online
-- Ejecutar este script en MySQL para crear la base de datos y tablas

-- Crear base de datos
CREATE DATABASE IF NOT EXISTS tienda_online CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tienda_online;

-- Tabla de usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    telefono VARCHAR(20),
    direccion TEXT,
    rol ENUM('CLIENTE', 'ADMIN') DEFAULT 'CLIENTE',
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Tabla de productos
CREATE TABLE IF NOT EXISTS productos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(200) NOT NULL,
    descripcion TEXT,
    precio DECIMAL(10,2) NOT NULL,
    stock INTEGER NOT NULL DEFAULT 0,
    categoria VARCHAR(100),
    imagen_url VARCHAR(500),
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Tabla de carrito de compras
CREATE TABLE IF NOT EXISTS carrito_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INTEGER NOT NULL DEFAULT 1,
    fecha_agregado TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_product (usuario_id, producto_id)
);

-- Tabla de órdenes
CREATE TABLE IF NOT EXISTS ordenes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    numero_orden VARCHAR(50) UNIQUE NOT NULL,
    estado ENUM('PENDIENTE', 'CONFIRMADA', 'ENVIADA', 'ENTREGADA', 'CANCELADA') DEFAULT 'PENDIENTE',
    total DECIMAL(10,2) NOT NULL,
    direccion_envio TEXT NOT NULL,
    metodo_pago VARCHAR(50) NOT NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
);

-- Tabla de items de órdenes
CREATE TABLE IF NOT EXISTS orden_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    orden_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INTEGER NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (orden_id) REFERENCES ordenes(id) ON DELETE CASCADE,
    FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE
);

-- Insertar usuario administrador por defecto
INSERT INTO usuarios (username, email, password_hash, nombre, apellido, rol) 
VALUES ('admin', 'admin@tienda.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfF6g5TqB9c2t5KJ8K8K8K8K', 'Administrador', 'Sistema', 'ADMIN')
ON DUPLICATE KEY UPDATE username = username;

-- Insertar productos de ejemplo
INSERT INTO productos (nombre, descripcion, precio, stock, categoria, imagen_url) VALUES
('Laptop HP Pavilion', 'Laptop HP Pavilion 15 pulgadas, Intel i5, 8GB RAM, 256GB SSD', 899.99, 10, 'Electrónicos', '/images/laptop-hp.jpg'),
('iPhone 14', 'iPhone 14 128GB, color azul, cámara de 12MP', 999.99, 5, 'Electrónicos', '/images/iphone14.jpg'),
('Samsung Galaxy S23', 'Samsung Galaxy S23 256GB, pantalla 6.1 pulgadas', 899.99, 8, 'Electrónicos', '/images/galaxy-s23.jpg'),
('MacBook Air M2', 'MacBook Air 13 pulgadas, chip M2, 8GB RAM, 256GB SSD', 1199.99, 3, 'Electrónicos', '/images/macbook-air.jpg'),
('Sony WH-1000XM4', 'Auriculares inalámbricos con cancelación de ruido', 349.99, 15, 'Electrónicos', '/images/sony-headphones.jpg'),
('iPad Air', 'iPad Air 10.9 pulgadas, 64GB, Wi-Fi', 599.99, 7, 'Electrónicos', '/images/ipad-air.jpg'),
('Nike Air Max 270', 'Zapatillas deportivas Nike Air Max 270', 150.00, 20, 'Ropa', '/images/nike-airmax.jpg'),
('Adidas Ultraboost 22', 'Zapatillas running Adidas Ultraboost 22', 180.00, 12, 'Ropa', '/images/adidas-ultraboost.jpg'),
('Camiseta Nike Dri-FIT', 'Camiseta deportiva Nike Dri-FIT para hombre', 35.00, 50, 'Ropa', '/images/nike-shirt.jpg'),
('Pantalón Adidas Tiro', 'Pantalón deportivo Adidas Tiro para entrenamiento', 45.00, 30, 'Ropa', '/images/adidas-pants.jpg');

-- Crear índices para mejorar rendimiento
CREATE INDEX idx_usuarios_email ON usuarios(email);
CREATE INDEX idx_usuarios_username ON usuarios(username);
CREATE INDEX idx_productos_categoria ON productos(categoria);
CREATE INDEX idx_productos_activo ON productos(activo);
CREATE INDEX idx_carrito_usuario ON carrito_items(usuario_id);
CREATE INDEX idx_ordenes_usuario ON ordenes(usuario_id);
CREATE INDEX idx_ordenes_estado ON ordenes(estado);
CREATE INDEX idx_orden_items_orden ON orden_items(orden_id);

-- Mostrar información de las tablas creadas
SHOW TABLES;
SELECT 'Base de datos tienda_online creada exitosamente' AS mensaje;
