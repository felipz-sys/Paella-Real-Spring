CREATE DATABASE script_restaurante;
USE script_restaurante;

-- =====================================
-- ROLES Y AUTENTICACIÓN
-- =====================================

CREATE TABLE roles (
   id_role_pk INT AUTO_INCREMENT PRIMARY KEY,
   name VARCHAR(20) NOT NULL,
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
   updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Tabla central de autenticación
CREATE TABLE usuarios_auth (
    id_auth_pk INT AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario VARCHAR(50) UNIQUE NOT NULL, 
    contrasena_hash VARCHAR(255) NOT NULL,
    id_role_fk INT NOT NULL,                   
    activo TINYINT(1) DEFAULT 1,               
    CONSTRAINT fk_auth_role FOREIGN KEY (id_role_fk) REFERENCES roles(id_role_pk)
);

-- =====================================
-- PERSONAS (EMPLEADOS Y CLIENTES)
-- =====================================
select*from clientes;
select*from pedidos;
SELECT * FROM domicilios;

CREATE TABLE empleados (
   id_emple_pk INT AUTO_INCREMENT PRIMARY KEY,
   nom_emple VARCHAR(25) NOT NULL,
   apellido_emple VARCHAR(30) NOT NULL,
   fecha_naci_emple DATE NOT NULL,
   tel_emple INT UNSIGNED NOT NULL,
   correo_emple VARCHAR(40) NOT NULL,
   direc_emple VARCHAR(50) NOT NULL,
   estado_emple ENUM ('activo', 'inactivo') NOT NULL,
   id_auth_fk INT UNIQUE,
   CONSTRAINT fk_empleado_auth FOREIGN KEY (id_auth_fk) REFERENCES usuarios_auth(id_auth_pk)
);

CREATE TABLE clientes (
   id_clien_pk INT AUTO_INCREMENT PRIMARY KEY,
   nom_clien VARCHAR(25) NOT NULL,
   apellido_clien VARCHAR(30) NOT NULL,
   fecha_naci_cliente DATE NOT NULL,
   tel_cliente INT UNSIGNED NOT NULL,
   correo_clien VARCHAR(40) NOT NULL,
   direc_clien VARCHAR(50) NOT NULL,
   estado_clien ENUM ('activo', 'inactivo') NOT NULL,
   id_auth_fk INT UNIQUE,
   CONSTRAINT fk_cliente_auth FOREIGN KEY (id_auth_fk) REFERENCES usuarios_auth(id_auth_pk)
);

-- =====================================
-- UBICACIONES
-- =====================================
CREATE TABLE localidades (
   id_local_pk INT AUTO_INCREMENT PRIMARY KEY,
   nom_local VARCHAR(15),
   cod_postal_local INT NOT NULL
);

CREATE TABLE barrios (
   id_barrio_pk INT AUTO_INCREMENT PRIMARY KEY,
   nom_barrio VARCHAR(50) NOT NULL,
   id_local_barrio_fk INT NOT NULL,
   CONSTRAINT fk_barrio_local FOREIGN KEY (id_local_barrio_fk) REFERENCES localidades (id_local_pk)
);

-- =====================================
-- PEDIDOS
-- =====================================
CREATE TABLE pedidos (
   id_pedido_pk INT AUTO_INCREMENT PRIMARY KEY,
   fecha_pedido DATE NOT NULL,
   estado_pedido ENUM ('pendiente', 'preparado', 'listo', 'entregado', 'cancelado') NOT NULL,
   tipo_pedido ENUM ('domicilio', 'evento') NOT NULL,
   total_pedido DECIMAL(10,2) NOT NULL DEFAULT 0.00,
   id_clien_pedido_fk INT NOT NULL,
   id_emple_pedido_fk INT NULL,
   CONSTRAINT fk_pedido_cliente FOREIGN KEY (id_clien_pedido_fk) REFERENCES clientes(id_clien_pk),
   CONSTRAINT fk_pedido_empleado FOREIGN KEY (id_emple_pedido_fk) REFERENCES empleados(id_emple_pk)
);

CREATE TABLE domicilios (
   id_domi_pk INT AUTO_INCREMENT PRIMARY KEY,
   direc_domi VARCHAR(60) NOT NULL,
   fecha_domi DATE NOT NULL,
   hora_entrega_domi TIME NOT NULL,
   estado_domi ENUM ('entregado', 'pendiente', 'en camino') NOT NULL,
   id_pedido_domi_fk INT NOT NULL,
   id_barrio_domi_fk INT NOT NULL,
   CONSTRAINT fk_domi_pedido FOREIGN KEY (id_pedido_domi_fk) REFERENCES pedidos (id_pedido_pk),
   CONSTRAINT fk_domi_barrio FOREIGN KEY (id_barrio_domi_fk) REFERENCES barrios (id_barrio_pk)
);

-- =====================================
-- EVENTOS Y MESAS
-- =====================================
CREATE TABLE mesas_eventos (
   id_mesa_pk INT AUTO_INCREMENT PRIMARY KEY,
   num_mesa INT NOT NULL,
   capa_mesa INT NOT NULL, 
   estado_mesa ENUM ('disponible', 'ocupada', 'reservada') NOT NULL
);

CREATE TABLE tipos_eventos (
   id_tipo_evento_pk INT AUTO_INCREMENT PRIMARY KEY, 
   nom_tipo_evento VARCHAR(20) NOT NULL,
   des_tipo_evento VARCHAR(50) NOT NULL
);

CREATE TABLE eventos (
   id_evento_pk INT AUTO_INCREMENT PRIMARY KEY,
   nom_evento VARCHAR(100) NOT NULL,
   tipo_evento VARCHAR(50) NOT NULL,
   desc_evento VARCHAR(500),
   fecha_evento DATETIME NOT NULL,
   cant_personas INT,
   direc_evento VARCHAR(255),
   telefono_contacto VARCHAR(20),
   estado_evento ENUM ('pendiente', 'en revisión', 'aprobado', 'rechazado', 'programado', 'en progreso', 'finalizado', 'cancelado') DEFAULT 'pendiente',
   fecha_creacion DATETIME DEFAULT CURRENT_TIMESTAMP,
   presupuesto_evento DOUBLE,
   observaciones VARCHAR(500),
   id_clien_evento_fk INT NOT NULL,
   id_pedido_evento_fk INT,
   CONSTRAINT fk_evento_cliente FOREIGN KEY (id_clien_evento_fk) REFERENCES clientes (id_clien_pk),
   CONSTRAINT fk_evento_pedido FOREIGN KEY (id_pedido_evento_fk) REFERENCES pedidos (id_pedido_pk)
);

-- =====================================
-- MENÚS Y PRODUCTOS
-- =====================================
CREATE TABLE tipos_menus (
   id_tipo_menu_pk INT AUTO_INCREMENT PRIMARY KEY,
   nom_tipo_menu VARCHAR(20) NOT NULL,
   des_tipo_menu VARCHAR(50) NOT NULL
);

CREATE TABLE menus (
   id_menu_pk INT AUTO_INCREMENT PRIMARY KEY,
   img_menu VARCHAR(255) NOT NULL,
   nom_menu VARCHAR(60) NOT NULL,
   precio_menu DECIMAL(10,2) NOT NULL,
   des_menu TEXT NOT NULL,
   id_tipo_menu_fk INT NOT NULL,
   disponible_menu TINYINT(1) DEFAULT 1,
   CONSTRAINT fk_menu_tipo FOREIGN KEY (id_tipo_menu_fk) REFERENCES tipos_menus (id_tipo_menu_pk)
);

-- Tabla de detalles pedidos-menús (relación entre pedidos y menús)
CREATE TABLE detalles_pedidos_menus (
   id_detalle_pedido_menu_pk INT AUTO_INCREMENT PRIMARY KEY,
   id_pedido_menu_fk INT NOT NULL,
   id_menu_pedido_fk INT NOT NULL,
   cant_detalle_pedi_menu INT NOT NULL,
   precio_detalle_pedi_menu DECIMAL(10,2) NOT NULL,
   subtotal_detalle_pedi_menu DECIMAL(10,2) NOT NULL,
   CONSTRAINT fk_detalle_pedido FOREIGN KEY (id_pedido_menu_fk) REFERENCES pedidos (id_pedido_pk),
   CONSTRAINT fk_detalle_menu FOREIGN KEY (id_menu_pedido_fk) REFERENCES menus (id_menu_pk)
);

-- =====================================
-- INVENTARIO (PROVEEDORES Y PRODUCTOS)
-- =====================================
CREATE TABLE proveedores (
   id_provee_pk INT AUTO_INCREMENT PRIMARY KEY,
   nom_provee VARCHAR(25) NOT NULL,
   apellido_provee VARCHAR(30),
   fecha_naci_provee DATE NOT NULL,
   tel_provee INT UNSIGNED NOT NULL,
   correo_provee VARCHAR(40) NOT NULL,
   direc_provee VARCHAR(50) NOT NULL,
   estado_provee ENUM ('activo', 'inactivo') NOT NULL
);

CREATE TABLE unidades_medidas (
   id_uni_medi_pk INT AUTO_INCREMENT PRIMARY KEY,
   nom_uni_medi VARCHAR(20) NOT NULL,
   tipo_uni_medi VARCHAR(8) NOT NULL
);

CREATE TABLE categorias_productos (
   id_cate_produ_pk INT AUTO_INCREMENT PRIMARY KEY,
   nom_cate VARCHAR(12) NOT NULL,
   des_cate VARCHAR(30) NOT NULL
);

CREATE TABLE productos (
   id_produ_pk INT AUTO_INCREMENT PRIMARY KEY,
   nom_produ VARCHAR(50) NOT NULL,
   cant_produ INT NOT NULL,
   fecha_venci_produ DATE NOT NULL,
   precio_uni_produ DECIMAL(10,2) NOT NULL,
   des_produ VARCHAR(30) NOT NULL,
   estado_produ ENUM ('disponible', 'no disponible', 'descontinuado') NOT NULL,
   id_provee_produ_fk INT NOT NULL,
   id_uni_medi_produ_fk INT NOT NULL,
   id_cate_produ_fk INT NOT NULL,
   CONSTRAINT fk_producto_proveedor FOREIGN KEY (id_provee_produ_fk) REFERENCES proveedores(id_provee_pk),
   CONSTRAINT fk_producto_unidad FOREIGN KEY (id_uni_medi_produ_fk) REFERENCES unidades_medidas (id_uni_medi_pk),
   CONSTRAINT fk_producto_categoria FOREIGN KEY (id_cate_produ_fk) REFERENCES categorias_productos (id_cate_produ_pk)
);

CREATE TABLE detalles_productos_menus (
   id_detalle_produ_menu_pk INT AUTO_INCREMENT PRIMARY KEY,
   id_produ_menu_fk INT NOT NULL,
   id_menu_produ_fk INT NOT NULL,
   cant_detalle_produ_menu INT NOT NULL,
   des_detalle_produ_menu VARCHAR(80) NOT NULL,
   CONSTRAINT fk_detalle_producto FOREIGN KEY (id_produ_menu_fk) REFERENCES productos (id_produ_pk),
   CONSTRAINT fk_detalle_menu_produ FOREIGN KEY (id_menu_produ_fk) REFERENCES menus (id_menu_pk)
);

CREATE TABLE movimientos_productos (
   id_movi_produ_pk INT AUTO_INCREMENT PRIMARY KEY,
   tipo_movi_produ ENUM ('entrada', 'salida') NOT NULL,
   motivo_movi_produ VARCHAR(20) NOT NULL,
   fecha_movi_produ DATE NOT NULL,
   cant_movi_produ INT NOT NULL,
   id_emple_movi_produ_fk INT NOT NULL,
   id_produ_movi_produ_fk INT NOT NULL,
   CONSTRAINT fk_movimiento_empleado FOREIGN KEY (id_emple_movi_produ_fk) REFERENCES empleados (id_emple_pk),
   CONSTRAINT fk_movimiento_producto FOREIGN KEY (id_produ_movi_produ_fk) REFERENCES productos (id_produ_pk)
);

-- =====================================
-- FACTURAS Y PAGOS
-- =====================================
CREATE TABLE metodos_pagos (
   id_met_pago_pk INT AUTO_INCREMENT PRIMARY KEY,
   tipo_met_pago VARCHAR (20) NOT NULL,
   des_met_pago VARCHAR(60) NULL
);

CREATE TABLE facturas (
   id_factu_pk INT AUTO_INCREMENT PRIMARY KEY,
   fecha_factu DATE NOT NULL,
   hora_factu TIME NOT NULL,
   total_factu DECIMAL(10,2) NOT NULL,
   id_clien_factu_fk INT NOT NULL,
   id_pedido_factu_fk INT NOT NULL,
   CONSTRAINT fk_factura_cliente FOREIGN KEY (id_clien_factu_fk) REFERENCES clientes (id_clien_pk),
   CONSTRAINT fk_factura_pedido FOREIGN KEY (id_pedido_factu_fk) REFERENCES pedidos (id_pedido_pk)
);

CREATE TABLE pagos (
   id_pago_pk INT AUTO_INCREMENT PRIMARY KEY,
   fecha_pago DATE NOT NULL,
   hora_pago TIME NOT NULL,
   monto_pago DECIMAL(10,2) NOT NULL,
   estado_pago ENUM ('pendiente', 'completado', 'rechazado') NOT NULL,
   id_met_pago_fk INT NOT NULL,
   id_factu_pago_fk INT NOT NULL,
   CONSTRAINT fk_pago_metodo FOREIGN KEY (id_met_pago_fk) REFERENCES metodos_pagos (id_met_pago_pk),
   CONSTRAINT fk_pago_factura FOREIGN KEY (id_factu_pago_fk) REFERENCES facturas (id_factu_pk)
);