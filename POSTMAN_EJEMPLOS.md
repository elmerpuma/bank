# Ejemplos de Pruebas en Postman

Esta guía contiene ejemplos de requests para probar los microservicios de Cliente y Cuenta.

## Importar Colección en Postman

1. Abre Postman
2. Click en **Import** (botón superior izquierdo)
3. Selecciona el archivo `POSTMAN_COLLECTION.json`
4. La colección se importará con todos los endpoints organizados

## Configuración Inicial

**IMPORTANTE**: Asegúrate de que ambos microservicios estén ejecutándose:
- Cliente Service: `http://localhost:8081`
- Cuenta Service: `http://localhost:8082`

## Endpoints del Microservicio de Clientes

### 1. Obtener todos los clientes
```
GET http://localhost:8081/api/clientes
```

**Respuesta esperada (200 OK):**
```json
[
  {
    "id": 1,
    "nombre": "Juan",
    "apellido": "Pérez",
    "email": "juan.perez@email.com",
    "documentoIdentidad": "12345678",
    "fechaCreacion": "2024-01-15T10:30:00",
    "activo": true
  },
  ...
]
```

### 2. Obtener cliente por ID
```
GET http://localhost:8081/api/clientes/1
```

**Respuesta esperada (200 OK):**
```json
{
  "id": 1,
  "nombre": "Juan",
  "apellido": "Pérez",
  "email": "juan.perez@email.com",
  "documentoIdentidad": "12345678",
  "fechaCreacion": "2024-01-15T10:30:00",
  "activo": true
}
```

### 3. Obtener clientes activos
```
GET http://localhost:8081/api/clientes/activos
```

### 4. Buscar clientes por nombre
```
GET http://localhost:8081/api/clientes/buscar?nombre=Juan
```

### 5. Crear nuevo cliente
```
POST http://localhost:8081/api/clientes
Content-Type: application/json
```

**Body:**
```json
{
  "nombre": "Pedro",
  "apellido": "Martínez",
  "email": "pedro.martinez@email.com",
  "documentoIdentidad": "99887766"
}
```

**Respuesta esperada (201 Created):**
```json
{
  "id": 4,
  "nombre": "Pedro",
  "apellido": "Martínez",
  "email": "pedro.martinez@email.com",
  "documentoIdentidad": "99887766",
  "fechaCreacion": "2024-01-15T12:00:00",
  "activo": true
}
```

### 6. Actualizar cliente
```
PUT http://localhost:8081/api/clientes/1
Content-Type: application/json
```

**Body:**
```json
{
  "nombre": "Juan Carlos",
  "apellido": "Pérez",
  "email": "juan.perez@email.com",
  "documentoIdentidad": "12345678",
  "activo": true
}
```

### 7. Eliminar cliente (soft delete)
```
DELETE http://localhost:8081/api/clientes/1
```

**Respuesta esperada (204 No Content)**

## Endpoints del Microservicio de Cuentas

### 1. Obtener todas las cuentas
```
GET http://localhost:8082/api/v1/cuentas
```

**Respuesta esperada (200 OK):**
```json
[
  {
    "id": 1,
    "clienteId": 1,
    "numeroCuenta": "CUENTA001",
    "tipoCuenta": "AHORROS",
    "saldo": 1000.00,
    "fechaCreacion": "2024-01-15T10:30:00",
    "activa": true,
    "clienteInfo": {
      "id": 1,
      "nombre": "Juan",
      "apellido": "Pérez",
      "email": "juan.perez@email.com"
    }
  },
  ...
]
```

### 2. Obtener cuenta por ID
```
GET http://localhost:8082/api/v1/cuentas/1
```

### 3. Obtener cuentas por cliente ID
```
GET http://localhost:8082/api/v1/cuentas/cliente/1
```

### 4. Obtener cuentas activas
```
GET http://localhost:8082/api/v1/cuentas/activas
```

### 5. Crear nueva cuenta
```
POST http://localhost:8082/api/v1/cuentas
Content-Type: application/json
```

**Body:**
```json
{
  "clienteId": 1,
  "numeroCuenta": "CUENTA004",
  "tipoCuenta": "AHORROS",
  "saldo": 500.00
}
```

**Tipos de cuenta válidos:**
- `AHORROS`
- `CORRIENTE`
- `PLAZO_FIJO`

**Respuesta esperada (201 Created):**
```json
{
  "id": 4,
  "clienteId": 1,
  "numeroCuenta": "CUENTA004",
  "tipoCuenta": "AHORROS",
  "saldo": 500.00,
  "fechaCreacion": "2024-01-15T12:00:00",
  "activa": true,
  "clienteInfo": {
    "id": 1,
    "nombre": "Juan",
    "apellido": "Pérez",
    "email": "juan.perez@email.com"
  }
}
```

### 6. Actualizar cuenta
```
PUT http://localhost:8082/api/v1/cuentas/1
Content-Type: application/json
```

**Body:**
```json
{
  "clienteId": 1,
  "numeroCuenta": "CUENTA001",
  "tipoCuenta": "CORRIENTE",
  "saldo": 1500.00,
  "activa": true
}
```

### 7. Depositar dinero
```
POST http://localhost:8082/api/v1/cuentas/1/depositar?monto=500.00
```

**Respuesta esperada (200 OK):**
```json
{
  "id": 1,
  "clienteId": 1,
  "numeroCuenta": "CUENTA001",
  "tipoCuenta": "AHORROS",
  "saldo": 1500.00,
  ...
}
```

### 8. Retirar dinero
```
POST http://localhost:8082/api/v1/cuentas/1/retirar?monto=300.00
```

**Respuesta esperada (200 OK):**
```json
{
  "id": 1,
  "clienteId": 1,
  "numeroCuenta": "CUENTA001",
  "tipoCuenta": "AHORROS",
  "saldo": 1200.00,
  ...
}
```

### 9. Eliminar cuenta (soft delete)
```
DELETE http://localhost:8082/api/v1/cuentas/1
```

**Respuesta esperada (204 No Content)**

## Escenarios de Prueba

### Escenario 1: Flujo Completo
1. Crear un cliente nuevo
2. Crear una cuenta para ese cliente
3. Depositar dinero en la cuenta
4. Retirar dinero de la cuenta
5. Verificar el saldo final

### Escenario 2: Validación de Cliente Duplicado
**Request:**
```
POST http://localhost:8081/api/clientes
Content-Type: application/json

{
  "nombre": "Test",
  "apellido": "Duplicado",
  "email": "juan.perez@email.com",
  "documentoIdentidad": "12345678"
}
```

**Respuesta esperada (409 Conflict):**
El sistema debe rechazar la creación porque el email o documento ya existe.

### Escenario 3: Validación de Cliente No Existe
**Request:**
```
POST http://localhost:8082/api/v1/cuentas
Content-Type: application/json

{
  "clienteId": 999,
  "numeroCuenta": "CUENTA999",
  "tipoCuenta": "AHORROS",
  "saldo": 100.00
}
```

**Respuesta esperada (400 Bad Request):**
El sistema debe rechazar la creación porque el cliente no existe en el microservicio de clientes.

### Escenario 4: Validación de Saldo Insuficiente
**Request:**
```
POST http://localhost:8082/api/v1/cuentas/1/retirar?monto=50000.00
```

**Respuesta esperada (400 Bad Request):**
El sistema debe rechazar el retiro porque no hay saldo suficiente.

## Códigos de Estado HTTP

- **200 OK**: Operación exitosa
- **201 Created**: Recurso creado exitosamente
- **204 No Content**: Operación exitosa sin contenido de respuesta
- **400 Bad Request**: Error en la solicitud (validación fallida)
- **404 Not Found**: Recurso no encontrado
- **409 Conflict**: Conflicto (recurso duplicado)
- **500 Internal Server Error**: Error interno del servidor

## Notas Importantes

1. **Orden de ejecución**: Asegúrate de que el microservicio de Clientes esté ejecutándose antes que el de Cuentas, ya que Cuenta Service necesita comunicarse con Cliente Service.

2. **IDs**: Los IDs se generan automáticamente. Si usas IDs específicos en los ejemplos, ajusta según los datos que tengas en tu base de datos.

3. **Base de datos**: La base de datos H2 es en memoria, por lo que los datos se pierden al reiniciar los servicios.

4. **Datos iniciales**: Los servicios cargan datos iniciales desde `data.sql`:
   - Clientes: IDs 1, 2, 3
   - Cuentas: IDs 1, 2, 3 (asociadas a clientes 1, 1, 2)

5. **Comunicación entre microservicios**: El servicio de Cuentas valida que el cliente exista antes de crear una cuenta, haciendo una llamada HTTP al servicio de Clientes.

## Variables de Entorno en Postman

Puedes crear variables de entorno en Postman para facilitar el cambio de URLs:

- `cliente_service_url`: `http://localhost:8081`
- `cuenta_service_url`: `http://localhost:8082`

Luego usa: `{{cliente_service_url}}/api/clientes`

