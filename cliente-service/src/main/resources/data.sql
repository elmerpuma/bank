MERGE INTO clientes (id, nombre, apellido, email, documento_identidad, fecha_creacion, activo) 
KEY(email)
VALUES 
(1, 'Juan', 'Pérez', 'juan.perez@email.com', '12345678', CURRENT_TIMESTAMP, true);

MERGE INTO clientes (id, nombre, apellido, email, documento_identidad, fecha_creacion, activo) 
KEY(email)
VALUES 
(2, 'María', 'González', 'maria.gonzalez@email.com', '87654321', CURRENT_TIMESTAMP, true);

MERGE INTO clientes (id, nombre, apellido, email, documento_identidad, fecha_creacion, activo) 
KEY(email)
VALUES 
(3, 'Carlos', 'Rodríguez', 'carlos.rodriguez@email.com', '11223344', CURRENT_TIMESTAMP, true);

-- Reiniciar la secuencia AUTO_INCREMENT para que el siguiente ID sea 4
ALTER TABLE clientes ALTER COLUMN id RESTART WITH 4;

