-- Ejecutar sobre la base laure_perfumeria. También se crea al iniciar Hibernate (ddl-auto=update).
CREATE TABLE IF NOT EXISTS solicitudes_atencion (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 codigo VARCHAR(36) NOT NULL UNIQUE,
 tipo VARCHAR(20) NOT NULL,
 correo VARCHAR(254) NOT NULL,
 nombre VARCHAR(150), documento VARCHAR(20), telefono VARCHAR(30), pedido VARCHAR(60),
 comentario VARCHAR(4000) NOT NULL, solucion_solicitada VARCHAR(2000),
 estado VARCHAR(20) NOT NULL, fecha_registro DATETIME(6) NOT NULL
);
