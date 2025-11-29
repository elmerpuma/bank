# Microservicios Banco - Cliente y Cuenta

Este proyecto implementa dos microservicios que se comunican entre sí utilizando Spring Boot 3.x con Java 17, programación funcional y reactiva.

## Arquitectura

El proyecto consta de dos microservicios independientes:

1. **cliente-service** (Puerto 8081): Microservicio para gestión de clientes
2. **cuenta-service** (Puerto 8082): Microservicio para gestión de cuentas bancarias

## Tecnologías Utilizadas

- **Spring Boot 3.2.0**
- **Java 17** (Records, Patrones funcionales)
- **Spring WebFlux** (Programación Reactiva)
- **Spring Data R2DBC** (Acceso a base de datos reactivo)
- **H2 Database** (Base de datos en memoria)
- **WebClient** (Comunicación HTTP reactiva entre microservicios)
- **JUnit 5** + **Mockito** + **AssertJ** (Pruebas unitarias)
- **Reactor Test** (Pruebas reactivas)

## Características Implementadas

### Programación Funcional y Reactiva

✅ **Records de Java 17**: Uso de Records para entidades y DTOs inmutables
✅ **Optional**: Manejo de valores opcionales para evitar NullPointerException
✅ **Supplier/Consumer/Predicate**: Uso de interfaces funcionales
✅ **Streams**: Manipulación de colecciones con filter, map, toList
✅ **Expresiones Lambda**: En lugar de clases anónimas
✅ **WebFlux**: Endpoints no bloqueantes
✅ **Manejo de errores**: En flujos reactivos con onErrorResume, onErrorMap
✅ **WebClient**: Para llamadas HTTP reactivas entre microservicios

### Pruebas Unitarias

✅ **Pruebas en RestController**: Con Mockito y JUnit 5
✅ **Pruebas en Service**: Con mocks de dependencias
✅ **AssertJ**: Para assertions más legibles
✅ **Reactor Test**: StepVerifier para pruebas reactivas
✅ **Cobertura**: Pruebas en endpoints y lógica de negocio

## Estructura del Proyecto

```
banco/
├── cliente-service/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/banco/cliente/
│   │   │   │   ├── controller/     # Controladores REST reactivos
│   │   │   │   ├── service/        # Lógica de negocio funcional
│   │   │   │   ├── repository/     # Repositorios R2DBC reactivos
│   │   │   │   ├── model/          # Records (Entidades y DTOs)
│   │   │   │   └── exception/      # Excepciones personalizadas
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       ├── schema.sql
│   │   │       └── data.sql
│   │   └── test/
│   │       └── java/com/banco/cliente/
│   │           ├── controller/      # Pruebas de controladores
│   │           └── service/         # Pruebas de servicios
│   └── pom.xml
│
└── cuenta-service/
    ├── src/
    │   ├── main/
    │   │   ├── java/com/banco/cuenta/
    │   │   │   ├── controller/     # Controladores REST reactivos
    │   │   │   ├── service/        # Lógica de negocio funcional
    │   │   │   ├── repository/     # Repositorios R2DBC reactivos
    │   │   │   ├── model/          # Records (Entidades y DTOs)
    │   │   │   ├── client/         # Cliente HTTP (WebClient)
    │   │   │   ├── config/         # Configuración de WebClient
    │   │   │   └── exception/      # Excepciones personalizadas
    │   │   └── resources/
    │   │       ├── application.yml
    │   │       ├── schema.sql
    │   │       └── data.sql
    │   └── test/
    │       └── java/com/banco/cuenta/
    │           ├── controller/      # Pruebas de controladores
    │           ├── service/         # Pruebas de servicios
    │           └── client/          # Pruebas de comunicación HTTP
    └── pom.xml
```

## Cómo Ejecutar

### Prerrequisitos

- Java 17 o superior
- Maven 3.6 o superior

### Ejecutar Cliente Service

```bash
cd cliente-service
mvn spring-boot:run
```

El servicio estará disponible en: `http://localhost:8081`

### Ejecutar Cuenta Service

```bash
cd cuenta-service
mvn spring-boot:run
```

El servicio estará disponible en: `http://localhost:8082`

**Nota**: Asegúrate de que el cliente-service esté ejecutándose antes de iniciar cuenta-service, ya que cuenta-service necesita comunicarse con cliente-service.

## Endpoints API

### Cliente Service (Puerto 8081)

- `GET /api/clientes` - Obtener todos los clientes
- `GET /api/clientes/{id}` - Obtener cliente por ID
- `GET /api/clientes/activos` - Obtener clientes activos
- `GET /api/clientes/buscar?nombre={nombre}` - Buscar clientes por nombre
- `POST /api/clientes` - Crear nuevo cliente
- `PUT /api/clientes/{id}` - Actualizar cliente
- `DELETE /api/clientes/{id}` - Eliminar cliente (soft delete)

### Cuenta Service (Puerto 8082)

- `GET /api/cuentas` - Obtener todas las cuentas
- `GET /api/cuentas/{id}` - Obtener cuenta por ID
- `GET /api/cuentas/cliente/{clienteId}` - Obtener cuentas por cliente
- `GET /api/cuentas/activas` - Obtener cuentas activas
- `POST /api/cuentas` - Crear nueva cuenta
- `PUT /api/cuentas/{id}` - Actualizar cuenta
- `POST /api/cuentas/{id}/depositar?monto={monto}` - Depositar dinero
- `POST /api/cuentas/{id}/retirar?monto={monto}` - Retirar dinero
- `DELETE /api/cuentas/{id}` - Eliminar cuenta (soft delete)

## Ejemplos de Uso

### Crear un Cliente

```bash
curl -X POST http://localhost:8081/api/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Juan",
    "apellido": "Pérez",
    "email": "juan.perez@email.com",
    "documentoIdentidad": "12345678"
  }'
```

### Crear una Cuenta

```bash
curl -X POST http://localhost:8082/api/cuentas \
  -H "Content-Type: application/json" \
  -d '{
    "clienteId": 1,
    "numeroCuenta": "CUENTA001",
    "tipoCuenta": "AHORROS",
    "saldo": 1000.00
  }'
```

### Depositar Dinero

```bash
curl -X POST "http://localhost:8082/api/cuentas/1/depositar?monto=500.00"
```

### Retirar Dinero

```bash
curl -X POST "http://localhost:8082/api/cuentas/1/retirar?monto=300.00"
```

## Ejecutar Pruebas

### Cliente Service

```bash
cd cliente-service
mvn test
```

### Cuenta Service

```bash
cd cuenta-service
mvn test
```

## Características de Programación Funcional Implementadas

### 1. Records de Java 17
- `Cliente`, `ClienteDTO` - Entidades y DTOs inmutables
- `Cuenta`, `CuentaDTO` - Entidades y DTOs inmutables

### 2. Optional y Manejo de Nulos
- Uso de `switchIfEmpty()` para manejar valores vacíos
- Validaciones con `filter()` antes de procesar

### 3. Interfaces Funcionales
- **Predicates**: `ES_CLIENTE_ACTIVO`, `ES_CUENTA_ACTIVA`, `ES_MONTO_VALIDO`
- **Suppliers**: `MENSAJE_CLIENTE_NO_ENCONTRADO`, `MENSAJE_CUENTA_NO_ENCONTRADA`
- **Functions**: `MANEJAR_ERROR` para manejo de errores

### 4. Streams y Operaciones Funcionales
- `filter()`: Filtrar elementos
- `map()`: Transformar elementos
- `flatMap()`: Aplanar y transformar
- `onErrorResume()`: Manejo de errores en flujos reactivos

### 5. Programación Reactiva
- **Mono**: Para operaciones que retornan un solo elemento
- **Flux**: Para operaciones que retornan múltiples elementos
- **StepVerifier**: Para pruebas de flujos reactivos

### 6. WebClient para Comunicación HTTP Reactiva
- Cliente HTTP no bloqueante para comunicación entre microservicios
- Manejo de timeouts y errores
- Integración con flujos reactivos

## Buenas Prácticas Implementadas

✅ **Separación de responsabilidades**: Controller, Service, Repository
✅ **Manejo de excepciones**: Excepciones personalizadas y manejo apropiado
✅ **Validación**: Uso de Bean Validation
✅ **Documentación**: Código documentado con JavaDoc
✅ **Inmutabilidad**: Uso de Records para datos inmutables
✅ **Pruebas**: Cobertura de pruebas unitarias
✅ **Configuración**: Archivos de configuración organizados

## Notas Adicionales

- La base de datos H2 es en memoria, por lo que los datos se pierden al reiniciar
- Los datos iniciales se cargan desde `data.sql`
- El servicio de cuentas valida que el cliente exista antes de crear una cuenta
- Las eliminaciones son "soft delete" (marcan el registro como inactivo)


