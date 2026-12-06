-- LAURE PERFUMERIA - Base de datos y datos de demostracion

-- Abrir en MySQL Workbench y ejecutar el archivo completo.

-- No elimina tablas ni modifica cuentas o productos existentes.

-- Administrador: admin@laure.com / Laure-Admin-2026!

-- Cliente: cliente@laure.com / Laure-Cliente-2026!

-- Cuentas para pruebas locales. Cambiar las claves antes de un uso real.

-- Los perfumes, precios y existencias son datos de ejemplo.

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS laure_perfumeria CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

USE laure_perfumeria;


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `categorias` (
  `id_categoria` bigint NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(255) DEFAULT NULL,
  `estado` varchar(255) DEFAULT NULL,
  `nombre` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_categoria`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `clientes` (
  `id_cliente` bigint NOT NULL AUTO_INCREMENT,
  `apellidos` varchar(255) DEFAULT NULL,
  `correo` varchar(255) DEFAULT NULL,
  `direccion` varchar(255) DEFAULT NULL,
  `estado` varchar(255) DEFAULT NULL,
  `fecha_registro` datetime(6) DEFAULT NULL,
  `nombres` varchar(255) DEFAULT NULL,
  `password_hash` varchar(255) DEFAULT NULL,
  `telefono` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_cliente`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `detalle_pedido` (
  `id_detalle` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` int DEFAULT NULL,
  `precio_unitario` decimal(12,2) DEFAULT NULL,
  `subtotal` decimal(12,2) DEFAULT NULL,
  `id_pedido` bigint NOT NULL,
  `id_producto` bigint NOT NULL,
  PRIMARY KEY (`id_detalle`),
  KEY `FKh10qteor08f4cbxhsf97qtgyk` (`id_pedido`),
  KEY `FKnwadx4gon4by0uw748yo8chit` (`id_producto`),
  CONSTRAINT `FKh10qteor08f4cbxhsf97qtgyk` FOREIGN KEY (`id_pedido`) REFERENCES `pedidos` (`id_pedido`),
  CONSTRAINT `FKnwadx4gon4by0uw748yo8chit` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `detalle_venta` (
  `id_detalle_venta` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` int DEFAULT NULL,
  `costo_unitario` decimal(12,2) DEFAULT NULL,
  `precio_unitario` decimal(12,2) DEFAULT NULL,
  `subtotal` decimal(12,2) DEFAULT NULL,
  `id_producto` bigint NOT NULL,
  `id_venta` bigint NOT NULL,
  PRIMARY KEY (`id_detalle_venta`),
  KEY `FKe92fd2auy9ms2pvac9b4n8ttq` (`id_producto`),
  KEY `FKgds50vmwbs8lxoti80iekstyi` (`id_venta`),
  CONSTRAINT `FKe92fd2auy9ms2pvac9b4n8ttq` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`),
  CONSTRAINT `FKgds50vmwbs8lxoti80iekstyi` FOREIGN KEY (`id_venta`) REFERENCES `ventas` (`id_venta`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `movimientos_inventario` (
  `id_movimiento` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` int DEFAULT NULL,
  `fecha_movimiento` datetime(6) DEFAULT NULL,
  `motivo` varchar(255) DEFAULT NULL,
  `referencia` varchar(255) DEFAULT NULL,
  `tipo_movimiento` varchar(255) DEFAULT NULL,
  `id_producto` bigint NOT NULL,
  `id_usuario` bigint NOT NULL,
  PRIMARY KEY (`id_movimiento`),
  KEY `FK7ttlcxcscpdu0wa9vhq6celdu` (`id_producto`),
  KEY `FKox35q6568f5qoh8ii09cihhqt` (`id_usuario`),
  CONSTRAINT `FK7ttlcxcscpdu0wa9vhq6celdu` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`),
  CONSTRAINT `FKox35q6568f5qoh8ii09cihhqt` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `pagos` (
  `id_pago` bigint NOT NULL AUTO_INCREMENT,
  `estado_pago` varchar(255) DEFAULT NULL,
  `fecha_pago` datetime(6) DEFAULT NULL,
  `fecha_registro` datetime(6) DEFAULT NULL,
  `metodo_pago` varchar(255) DEFAULT NULL,
  `monto` decimal(12,2) DEFAULT NULL,
  `observaciones` varchar(255) DEFAULT NULL,
  `referencia` varchar(255) DEFAULT NULL,
  `id_pedido` bigint NOT NULL,
  PRIMARY KEY (`id_pago`),
  KEY `FKrfg5sdbj438hkscav9i92bmct` (`id_pedido`),
  CONSTRAINT `FKrfg5sdbj438hkscav9i92bmct` FOREIGN KEY (`id_pedido`) REFERENCES `pedidos` (`id_pedido`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `pedidos` (
  `id_pedido` bigint NOT NULL AUTO_INCREMENT,
  `costo_envio` decimal(12,2) DEFAULT NULL,
  `estado_pedido` varchar(255) DEFAULT NULL,
  `fecha_pedido` datetime(6) DEFAULT NULL,
  `observaciones` varchar(255) DEFAULT NULL,
  `subtotal` decimal(12,2) DEFAULT NULL,
  `total` decimal(12,2) DEFAULT NULL,
  `id_cliente` bigint NOT NULL,
  PRIMARY KEY (`id_pedido`),
  KEY `FKdnomiluem4t3x66t6b9aher47` (`id_cliente`),
  CONSTRAINT `FKdnomiluem4t3x66t6b9aher47` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id_cliente`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `producto_imagenes` (
  `id_producto` bigint NOT NULL,
  `imagen_url` varchar(255) NOT NULL,
  `orden` int NOT NULL,
  PRIMARY KEY (`id_producto`,`orden`),
  CONSTRAINT `FKhc1x61r49rcjwprrsbvcqeo6a` FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`),
  CONSTRAINT `producto_imagenes_chk_1` CHECK ((`orden` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `productos` (
  `id_producto` bigint NOT NULL AUTO_INCREMENT,
  `costo_unitario` decimal(12,2) DEFAULT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `estado` varchar(255) DEFAULT NULL,
  `fecha_actualizacion` datetime(6) DEFAULT NULL,
  `fecha_creacion` datetime(6) DEFAULT NULL,
  `imagen_url` varchar(255) DEFAULT NULL,
  `marca` varchar(255) DEFAULT NULL,
  `nombre` varchar(255) DEFAULT NULL,
  `precio_venta` decimal(12,2) DEFAULT NULL,
  `stock` int DEFAULT NULL,
  `id_categoria` bigint NOT NULL,
  PRIMARY KEY (`id_producto`),
  KEY `FKdtoa37luoxhhvbicrfiu5ygbj` (`id_categoria`),
  CONSTRAINT `FKdtoa37luoxhhvbicrfiu5ygbj` FOREIGN KEY (`id_categoria`) REFERENCES `categorias` (`id_categoria`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `usuarios` (
  `id_usuario` bigint NOT NULL AUTO_INCREMENT,
  `apellidos` varchar(255) DEFAULT NULL,
  `correo` varchar(255) DEFAULT NULL,
  `estado` varchar(255) DEFAULT NULL,
  `fecha_registro` datetime(6) DEFAULT NULL,
  `nombres` varchar(255) DEFAULT NULL,
  `password_hash` varchar(255) DEFAULT NULL,
  `rol` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `ventas` (
  `id_venta` bigint NOT NULL AUTO_INCREMENT,
  `estado` varchar(255) DEFAULT NULL,
  `fecha_venta` datetime(6) DEFAULT NULL,
  `total_venta` decimal(12,2) DEFAULT NULL,
  `id_pedido` bigint NOT NULL,
  `id_usuario` bigint NOT NULL,
  PRIMARY KEY (`id_venta`),
  UNIQUE KEY `UK3hseenfpcew653899qnr73qmq` (`id_pedido`),
  KEY `FKngvsjlvvv240ohesoj9e87s3h` (`id_usuario`),
  CONSTRAINT `FKag1haxuxavk22ogq9vkjye52x` FOREIGN KEY (`id_pedido`) REFERENCES `pedidos` (`id_pedido`),
  CONSTRAINT `FKngvsjlvvv240ohesoj9e87s3h` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;



START TRANSACTION;

INSERT INTO categorias (nombre, descripcion, estado) SELECT 'Floral', 'Fragancias de rosas, jazmin y flores blancas.', 'ACTIVO' WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre='Floral');

INSERT INTO categorias (nombre, descripcion, estado) SELECT 'Amaderada', 'Notas de cedro, sandalo y vetiver.', 'ACTIVO' WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre='Amaderada');

INSERT INTO categorias (nombre, descripcion, estado) SELECT 'Citrica', 'Aromas frescos de bergamota, naranja y limon.', 'ACTIVO' WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre='Citrica');

INSERT INTO categorias (nombre, descripcion, estado) SELECT 'Oriental', 'Fragancias calidas con ambar y especias.', 'ACTIVO' WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre='Oriental');

INSERT INTO categorias (nombre, descripcion, estado) SELECT 'Gourmand', 'Notas dulces de vainilla y caramelo.', 'ACTIVO' WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre='Gourmand');

INSERT INTO categorias (nombre, descripcion, estado) SELECT 'Fresca', 'Aromas ligeros, verdes y acuaticos.', 'ACTIVO' WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre='Fresca');

INSERT INTO productos (id_categoria,nombre,descripcion,marca,precio_venta,costo_unitario,stock,imagen_url,estado,fecha_creacion,fecha_actualizacion) SELECT (SELECT MIN(id_categoria) FROM categorias WHERE nombre='Floral'),'Rose Elegance','Eau de parfum de 100 ml. Rosa, jazmin y almizcle suave.','Laure Perfumeria',149.90,72.00,18,'/assets/images/floral_olfativoa.png','ACTIVO',NOW(),NOW() WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre='Rose Elegance' AND marca='Laure Perfumeria');

INSERT INTO producto_imagenes (id_producto,orden,imagen_url) SELECT p.id_producto,0,p.imagen_url FROM productos p WHERE p.nombre='Rose Elegance' AND p.marca='Laure Perfumeria' AND NOT EXISTS (SELECT 1 FROM producto_imagenes i WHERE i.id_producto=p.id_producto);

INSERT INTO productos (id_categoria,nombre,descripcion,marca,precio_venta,costo_unitario,stock,imagen_url,estado,fecha_creacion,fecha_actualizacion) SELECT (SELECT MIN(id_categoria) FROM categorias WHERE nombre='Amaderada'),'Bosque de Cedro','Eau de parfum de 100 ml. Cedro, sandalo y vetiver.','Laure Perfumeria',179.90,88.00,15,'/assets/images/AmaderadoOlfativas.png','ACTIVO',NOW(),NOW() WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre='Bosque de Cedro' AND marca='Laure Perfumeria');

INSERT INTO producto_imagenes (id_producto,orden,imagen_url) SELECT p.id_producto,0,p.imagen_url FROM productos p WHERE p.nombre='Bosque de Cedro' AND p.marca='Laure Perfumeria' AND NOT EXISTS (SELECT 1 FROM producto_imagenes i WHERE i.id_producto=p.id_producto);

INSERT INTO productos (id_categoria,nombre,descripcion,marca,precio_venta,costo_unitario,stock,imagen_url,estado,fecha_creacion,fecha_actualizacion) SELECT (SELECT MIN(id_categoria) FROM categorias WHERE nombre='Citrica'),'Citrus Lumiere','Eau de parfum de 100 ml. Bergamota, naranja y limon.','Laure Perfumeria',129.90,58.00,25,'/assets/images/CitricoOlfativas.png','ACTIVO',NOW(),NOW() WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre='Citrus Lumiere' AND marca='Laure Perfumeria');

INSERT INTO producto_imagenes (id_producto,orden,imagen_url) SELECT p.id_producto,0,p.imagen_url FROM productos p WHERE p.nombre='Citrus Lumiere' AND p.marca='Laure Perfumeria' AND NOT EXISTS (SELECT 1 FROM producto_imagenes i WHERE i.id_producto=p.id_producto);

INSERT INTO productos (id_categoria,nombre,descripcion,marca,precio_venta,costo_unitario,stock,imagen_url,estado,fecha_creacion,fecha_actualizacion) SELECT (SELECT MIN(id_categoria) FROM categorias WHERE nombre='Oriental'),'Ambar Nocturno','Eau de parfum de 100 ml. Ambar, especias y un fondo calido.','Laure Perfumeria',199.90,99.00,12,'/assets/images/OrientalOfativas.png','ACTIVO',NOW(),NOW() WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre='Ambar Nocturno' AND marca='Laure Perfumeria');

INSERT INTO producto_imagenes (id_producto,orden,imagen_url) SELECT p.id_producto,0,p.imagen_url FROM productos p WHERE p.nombre='Ambar Nocturno' AND p.marca='Laure Perfumeria' AND NOT EXISTS (SELECT 1 FROM producto_imagenes i WHERE i.id_producto=p.id_producto);

INSERT INTO productos (id_categoria,nombre,descripcion,marca,precio_venta,costo_unitario,stock,imagen_url,estado,fecha_creacion,fecha_actualizacion) SELECT (SELECT MIN(id_categoria) FROM categorias WHERE nombre='Gourmand'),'Vainilla Dorada','Eau de parfum de 100 ml. Vainilla, caramelo y madera suave.','Laure Perfumeria',159.90,75.00,20,'/assets/images/VainillaOlfativa.png','ACTIVO',NOW(),NOW() WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre='Vainilla Dorada' AND marca='Laure Perfumeria');

INSERT INTO producto_imagenes (id_producto,orden,imagen_url) SELECT p.id_producto,0,p.imagen_url FROM productos p WHERE p.nombre='Vainilla Dorada' AND p.marca='Laure Perfumeria' AND NOT EXISTS (SELECT 1 FROM producto_imagenes i WHERE i.id_producto=p.id_producto);

INSERT INTO productos (id_categoria,nombre,descripcion,marca,precio_venta,costo_unitario,stock,imagen_url,estado,fecha_creacion,fecha_actualizacion) SELECT (SELECT MIN(id_categoria) FROM categorias WHERE nombre='Fresca'),'Brisa de Autor','Eau de parfum de 100 ml. Notas verdes, acuaticas y almizcle.','Laure Perfumeria',139.90,64.00,22,'/assets/images/ColeccionDeAutor.png','ACTIVO',NOW(),NOW() WHERE NOT EXISTS (SELECT 1 FROM productos WHERE nombre='Brisa de Autor' AND marca='Laure Perfumeria');

INSERT INTO producto_imagenes (id_producto,orden,imagen_url) SELECT p.id_producto,0,p.imagen_url FROM productos p WHERE p.nombre='Brisa de Autor' AND p.marca='Laure Perfumeria' AND NOT EXISTS (SELECT 1 FROM producto_imagenes i WHERE i.id_producto=p.id_producto);

INSERT INTO usuarios (nombres,apellidos,correo,password_hash,rol,estado,fecha_registro) SELECT 'Administrador','Laure','admin@laure.com','$2a$10$vIFFdxeIV6puVim1zbtmZe2L8Ahynb/U9UUa3QCoTVj9v8OwtsTp6','ADMIN','ACTIVO',NOW() WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE correo='admin@laure.com');

INSERT INTO clientes (nombres,apellidos,correo,password_hash,telefono,direccion,estado,fecha_registro) SELECT 'Cliente','Demo','cliente@laure.com','$2a$10$CZFgnSq3.QbW9laxmjzDu.fIieKRsu/yBhENY0imsfkaN22mNEd3C','999000111','Direccion de prueba - Lima','ACTIVO',NOW() WHERE NOT EXISTS (SELECT 1 FROM clientes WHERE correo='cliente@laure.com');

COMMIT;

SELECT nombre,marca,precio_venta,stock,estado FROM productos;

SELECT nombres,correo,rol,estado FROM usuarios;

SELECT nombres,correo,estado FROM clientes;
