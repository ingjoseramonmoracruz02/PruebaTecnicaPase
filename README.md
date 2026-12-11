# Prueba técnica – API de gestión de órdenes de transporte

API REST para una empresa de movilidad: registrar conductores, crear órdenes de transporte,
controlar su flujo de estados y asignarles un conductor con sus documentos (PDF e imagen).
La hice con **arquitectura de microservicios**.

**Tecnologías:** Java 17, Spring Boot 3.5.4, Spring Cloud 2025.0.0 (Eureka, Gateway, OpenFeign),
Spring Security con JWT (OAuth2 Authorization Server y Resource Server), Spring Data JPA,
Oracle Database, Lombok, Swagger (springdoc), JUnit 5, Mockito y Docker.

## Arquitectura

```
                 ┌──────────────┐
  Cliente ─────► │   gateway    │ :8090   Entrada única: enruta y valida JWT + roles
                 └──────┬───────┘
                        │ lb:// (busca los servicios en Eureka)
        ┌───────────────┼────────────────┐
        ▼               ▼                ▼
 ┌────────────┐  ┌─────────────┐   ┌──────────┐
 │conductores │◄─│   ordenes   │   │   auth   │ :9000   Login y emisión del JWT
 │   :8081    │  │    :8082    │   └──────────┘
 └─────┬──────┘  └──────┬──────┘
       │  Feign: ordenes le pregunta a conductores si el conductor existe y está activo
       ▼                ▼
   Oracle — un esquema por servicio (CONDUCTORES, ORDENES, AUTH)

 ┌──────────┐
 │  eureka  │ :8761   Registro de servicios
 └──────────┘
```

| Módulo | Puerto | Qué hace |
|---|---|---|
| `eureka` | 8761 | Servidor de descubrimiento: cada servicio se registra aquí |
| `gateway` | 8090 | Punto de entrada; enruta a cada servicio y valida el token y el rol |
| `auth` | 9000 | Login; firma el JWT con una llave RSA |
| `conductores` | 8081 | Alta de conductores, listado de activos y consulta por id |
| `ordenes` | 8082 | Órdenes, cambios de estado, filtros, asignación de conductor y archivos |
| `commons` | — | Librería compartida: DTOs, excepciones, manejo global de errores y cliente Feign |

## Cómo levantar el proyecto

### Opción 1: con Docker (recomendada)

Solo se necesita Docker Desktop. Desde la raíz del proyecto:

```
copy .env.example .env
docker compose up --build
```

(En Linux/Mac: `cp .env.example .env`)

Esto levanta Oracle, crea los usuarios y tablas con `database/script.sql` y después levanta los
5 servicios. La primera vez tarda varios minutos (descarga imágenes y dependencias, y Oracle
tarda en arrancar). Cuando termine, en http://localhost:8761 deben aparecer `CONDUCTORES`,
`ORDENES` y `GATEWAY`.

- Detener: `docker compose down`
- Detener y borrar los datos: `docker compose down -v`

### Opción 2: en local (sin Docker)

1. Tengo Oracle Database Free instalado (PDB `FREEPDB1`, puerto 1521). Desde SQL Developer, con un
   usuario administrador conectado a `localhost:1521/FREEPDB1`, corro el script
   `database/script.sql`. Crea los usuarios `conductores`, `ordenes` y `auth` y las tablas de
   negocio. Las tablas de `auth` las crea Hibernate al arrancar.
2. Instalo la librería compartida (no hace falta tener Maven, cada módulo trae `mvnw`):
   ```
   cd commons
   .\mvnw clean install
   ```
3. Levanto los servicios en este orden: **eureka → auth → conductores → ordenes → gateway**
   (desde IntelliJ o con `.\mvnw spring-boot:run` en cada carpeta).
4. La conexión a la base y los puertos se pueden cambiar con variables de entorno
   (`DB_URL`, `DB_USER`, `DB_PASS`, `PORT`...). Cada módulo trae un `.env.example` con los valores.

## Cómo probarlo

### 1. Obtener el token

Usuarios de prueba (se crean solos al arrancar `auth`):

| Usuario | Contraseña | Rol | Puede |
|---|---|---|---|
| `admin` | `admin` | ADMIN | Consultar, crear y modificar |
| `usuario` | `usuario` | USER | Solo consultar (GET) |

```
POST http://localhost:8090/api/auth/login
{ "username": "admin", "password": "admin" }
```

Regresa `{ "token": "eyJ...", "tipo": "Bearer", "expiraEnSegundos": 3600 }`.

### 2. Swagger

- Conductores: http://localhost:8081/swagger-ui.html
- Órdenes: http://localhost:8082/swagger-ui.html

En cada uno: botón **Authorize** → pegar el token.

### 3. Recorrido completo

| # | Petición | Body | Resultado |
|---|---|---|---|
| 1 | `POST /api/conductores` | `{"name":"Juan Pérez López","licenseNumber":"MX-CDMX-123456"}` | 201, nace activo |
| 2 | `GET /api/conductores/activos` | — | 200 |
| 3 | `POST /api/ordenes` | `{"origin":"Av. Insurgentes Sur 1602, CDMX","destination":"Aeropuerto Internacional, CDMX"}` | 201, nace en CREATED |
| 4 | `GET /api/ordenes?status=CREATED&origin=insurgentes` | — | 200 |
| 5 | `POST /api/ordenes/{id}/asignacion` | `{"driverId":"<id del conductor>"}` | 201 |
| 6 | `POST /api/ordenes/{id}/asignacion/pdf` | archivo PDF (campo `archivo`) | 201 |
| 7 | `POST /api/ordenes/{id}/asignacion/imagen` | archivo PNG o JPG (campo `archivo`) | 201 |
| 8 | `GET /api/ordenes/{id}/asignacion` | — | 200 con los archivos |
| 9 | `PATCH /api/ordenes/{id}/estado` | `{"status":"IN_TRANSIT"}` | 200 |
| 10 | `PATCH /api/ordenes/{id}/estado` | `{"status":"DELIVERED"}` | 200 |
| 11 | `PATCH /api/ordenes/{id}/estado` | `{"status":"CANCELLED"}` | 409, ya fue entregada |

## Endpoints

Todos pasan por el gateway (`http://localhost:8090`).

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/login` | Login, regresa el JWT |
| POST | `/api/conductores` | Crear conductor |
| GET | `/api/conductores/activos` | Listar conductores activos |
| GET | `/api/conductores/{id}` | Consultar conductor |
| POST | `/api/ordenes` | Crear orden |
| GET | `/api/ordenes/{id}` | Consultar orden |
| GET | `/api/ordenes?status=&desde=&hasta=&origin=&destination=` | Listar con filtros opcionales y combinables |
| PATCH | `/api/ordenes/{id}/estado` | Cambiar estado |
| POST | `/api/ordenes/{id}/asignacion` | Asignar conductor |
| GET | `/api/ordenes/{id}/asignacion` | Consultar asignación y archivos |
| POST | `/api/ordenes/{id}/asignacion/pdf` | Agregar PDF |
| POST | `/api/ordenes/{id}/asignacion/imagen` | Agregar imagen (.png, .jpg) |

## Estructura

```
auth/            → login y emisión del JWT
commons/         → librería compartida
  dto            → Request y Response (records con validaciones)
  enums          → OrderStatus (flujo de estados) y FileType
  exceptions     → excepciones de negocio y manejo global de errores (ProblemDetail)
  mapper         → interfaz CommonMapper
  clients        → DriverClient (Feign)
  configuration  → FeignConfig (reenvía el token entre servicios)
  docs           → ProblemaDoc para documentar los errores en Swagger
conductores/ y ordenes/
  controller     → endpoints REST, validación con @Valid
  services       → reglas de negocio
  mapper         → convierte entre DTOs y entidades
  repository     → consultas a Oracle (Spring Data JPA)
  entities       → tablas
  configuration  → seguridad (JWT) y Swagger
eureka/          → servidor de descubrimiento
gateway/         → API Gateway reactivo
database/        → script.sql (y docker-init.sql para Docker)
docker-compose.yml
```

## Cómo resolví los requerimientos

| Requerimiento | Cómo lo resolví |
|---|---|
| Microservicios | Separé por contexto de negocio: `conductores` y `ordenes`, más `auth`, `gateway` y `eureka`. Cada servicio tiene su propio esquema en Oracle y no lee las tablas de otro |
| Cambiar el estado con flujo válido | El enum `OrderStatus` tiene `canTransitionTo()`: CREATED → IN_TRANSIT → DELIVERED, y CANCELLED desde CREATED o IN_TRANSIT. DELIVERED y CANCELLED son finales. Si la transición no es válida → 409 |
| Una orden no viaja sin conductor | Regla que agregué: no puede pasar a IN_TRANSIT si no tiene conductor asignado → 409 |
| Filtros por status, fecha, origen y destino | `Specification` de JPA: cada filtro es opcional y se combinan. Origen y destino buscan por texto contenido sin distinguir mayúsculas. La tabla tiene índices en esas columnas |
| Asignar conductor solo si está activo y la orden en CREATED | `ordenes` valida la orden y le pregunta a `conductores` por Feign (con Eureka, sin IPs fijas). Orden en otro estado, ya asignada o conductor inactivo → 409; conductor inexistente → 404; servicio caído → 503 |
| Agregar PDF e imagen | Valido el tipo por los primeros bytes del archivo (*magic bytes*), no solo por la extensión: un `.exe` renombrado a `.pdf` se rechaza con 400. El archivo se guarda en disco con nombre UUID y la metadata en Oracle |
| Licencia de conductor única | El service revisa `existsByLicenseNumber` y responde 409; además hay un `UNIQUE` en Oracle por si dos peticiones llegan al mismo tiempo |
| Seguridad JWT | `auth` firma el token con una llave privada RSA y publica la pública en `/oauth2/jwks`. El gateway y cada servicio validan el token (si alguien entra directo al puerto del servicio, igual necesita token). Roles: USER solo lee, ADMIN escribe |
| Validaciones en DTO | `@Valid` con `@NotBlank`, `@Size`, `@NotNull` (`jakarta.validation`, que es el paquete que usa Spring Boot 3 en lugar de `javax.validation`) |
| Manejo de errores | `@RestControllerAdvice` en commons que regresa `ProblemDetail` (RFC 9457) con el código correcto y, en validaciones, la lista de errores por campo |
| Logging estructurado | Logging en JSON (formato ECS) nativo de Spring Boot, con logs de negocio en cada operación |
| Mapeo entidad ↔ DTO | Mapeo manual con una interfaz común `CommonMapper` |
| Docker | Un `Dockerfile` multi-etapa por servicio (compila con Maven y corre solo con el JRE) y un `docker-compose.yml` que levanta Oracle y todos los servicios |

## Base de datos

`database/script.sql` crea:

- Usuarios `conductores`, `ordenes` y `auth`, cada uno solo con los permisos que necesita.
- `CONDUCTORES.DRIVERS`
- `ORDENES.ORDERS`, `ORDENES.ORDER_ASSIGNMENTS` y `ORDENES.ASSIGNMENT_FILES`

Decisiones:
- Los ids son UUID guardados como `VARCHAR2(36)`.
- `active` es `NUMBER(1)` con `CHECK (0,1)` para que sea compatible con Oracle 19c, que no tiene `BOOLEAN`.
- La tabla se llama `ORDERS` porque `ORDER` es palabra reservada.
- `driver_id` en las asignaciones no tiene llave foránea porque el conductor vive en otro esquema y otro servicio.

## Respuestas de error

| Código | Cuándo |
|---|---|
| 400 | Datos inválidos o archivo con formato incorrecto |
| 401 | Sin token, token inválido o usuario/contraseña incorrectos |
| 403 | El rol no tiene permiso (USER intentando crear o modificar) |
| 404 | No existe la orden, el conductor o la asignación |
| 409 | Transición inválida, licencia duplicada, orden ya asignada o conductor inactivo |
| 503 | El servicio de conductores no responde |

Ejemplo:

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "No se puede cambiar la orden de DELIVERED a CANCELLED",
  "instance": "/api/ordenes/032e35c4-7940-451f-bdf7-0b4194582b7f/estado"
}
```

## Pruebas unitarias

Con JUnit 5, Mockito y AssertJ. Prueban la lógica de los services sin base de datos: los repositorios y el cliente Feign son mocks, y los mappers se usan reales (`@Spy`).

| Clase | Qué prueba |
|---|---|
| `conductores/.../services/DriverServiceImplTest` | Registro (nace activo, licencia duplicada → 409 sin guardar), listado de activos, lista vacía, consulta por id y conductor inexistente (404) |
| `ordenes/.../services/OrderStatusTest` | Las 14 combinaciones del flujo de estados con una prueba parametrizada (`@CsvSource`) |
| `ordenes/.../services/OrderServiceImplTest` | Crear orden en CREATED, consulta, transiciones válidas e inválidas, IN_TRANSIT sin conductor, filtros y rango de fechas inválido |
| `ordenes/.../services/AssignmentServiceImplTest` | Asignación válida, orden que no está en CREATED, orden ya asignada, conductor inactivo o inexistente (respuesta 404 de Feign), orden inexistente, carga de PDF y archivo sin asignación |

Para correrlas:

```
cd conductores
.\mvnw test

cd ordenes
.\mvnw test
```

## Entregables

- Código: este repositorio
- Script de la base de datos: `database/script.sql`
- Docker: un `Dockerfile` por servicio y `docker-compose.yml`
- Documentación de la API: Swagger en cada servicio
- Pruebas unitarias: `src/test/java` de `conductores` y `ordenes`