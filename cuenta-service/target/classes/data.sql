MERGE INTO cuentas (id, cliente_id, numero_cuenta, tipo_cuenta, saldo, fecha_creacion, activa) 
KEY(numero_cuenta)
VALUES 
(1, 1, 'CUENTA001', 'AHORROS', 1000.00, CURRENT_TIMESTAMP, true);

MERGE INTO cuentas (id, cliente_id, numero_cuenta, tipo_cuenta, saldo, fecha_creacion, activa) 
KEY(numero_cuenta)
VALUES 
(2, 1, 'CUENTA002', 'CORRIENTE', 500.00, CURRENT_TIMESTAMP, true);

MERGE INTO cuentas (id, cliente_id, numero_cuenta, tipo_cuenta, saldo, fecha_creacion, activa) 
KEY(numero_cuenta)
VALUES 
(3, 2, 'CUENTA003', 'AHORROS', 2000.00, CURRENT_TIMESTAMP, true);

-- Reiniciar la secuencia AUTO_INCREMENT para que el siguiente ID sea 4
ALTER TABLE cuentas ALTER COLUMN id RESTART WITH 4;

