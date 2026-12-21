# Catálogo de Productos Financieros y Solicitudes de Apertura

Solución compuesta por dos microservicios en Java con Spring Boot (`api-productos` y `api-solicitudes`), un punto de entrada único con Spring Cloud Gateway Server WebMVC (`api-gateway`), un frontend en Angular (`front`), PostgreSQL 18 con esquemas separados y Apache Kafka para eventos asíncronos.

---

## 1. Descripción de la solución y decisiones técnicas

El sistema digitaliza el ciclo de vida del catálogo bancario (`CUENTA_AHORROS`, `CUENTA_CORRIENTE`, `CDT`, `TARJETA_CREDITO` y `CREDITO_CONSUMO`) y el flujo de solicitudes de apertura:

* **`api-productos` (puerto interno `8081`)**: dueño del catálogo. Permite registrar, consultar por código, listar con paginación y filtros (`tipo`, `estado`, `tasaMin`, `tasaMax`), actualizar y desactivar productos (borrado lógico a `INACTIVO`).
* **`api-solicitudes` (puerto interno `8082`)**: recibe solicitudes de apertura, consulta de forma síncrona a `api-productos` para validar reglas de negocio, permite consultar por `id` o por documento del cliente y aprobar solicitudes `PENDIENTE`.
* **`api-gateway` (puerto público `8080`)**: única entrada HTTP desde el exterior. Gestiona CORS, inicio/cierre de sesión con cookie `HttpOnly` (`PF_SESSION`), traducción de la cookie a `Authorization: Bearer <jwt>` y propagación de `X-Correlation-Id`.
* **`front` (puerto público `4200`)**: aplicación Angular servida con Nginx que consume únicamente `http://localhost:8080` con pantallas de login, gestión de productos y gestión/aprobación de solicitudes.

### Decisiones técnicas principales

* **Arquitectura hexagonal en ambos microservicios**: el dominio (`domain/model`, `domain/exception`, `domain/port`) concentra las invariantes de negocio en `record` de Java (`Producto` y `Solicitud`), desacoplado de Spring MVC, JPA, HTTP y Kafka.
* **Apache Kafka frente a RabbitMQ**: se eligió Kafka porque el desactivado de un producto (`productos.desactivado`) es un evento de dominio particionable por `codigoProducto` como llave de mensaje, lo que conserva el orden por producto y permite reprocesamiento seguro apoyado en un consumidor idempotente.
* **RestClient + Resilience4j en la comunicación síncrona**: al crear una solicitud, `api-solicitudes` consulta `GET /api/v1/productos/{codigo}?soloActivos=false` usando `RestClient` protegido con `TimeLimiter`, `CircuitBreaker` y `Retry` configurados en `application.yml`. Un `404` se interpreta como `"producto no encontrado"` sin abrir el circuito; fallos de red, *timeout* o `5xx` responden `503 Service Unavailable` sin aprobar ni perder la solicitud.
* **PostgreSQL 18 con dos esquemas (`productos` y `solicitudes`)**: aísla los datos y credenciales de cada microservicio (`PRODUCTOS_DB_USER` y `SOLICITUDES_DB_USER`) en una única instancia ligera para desarrollo local.
* **Spring Security + JWT (`HS256`) con cookie `HttpOnly`**: `api-gateway` autentica usuarios con `BCryptPasswordEncoder`, firma el JWT con `JWT_SECRET` y lo almacena en la cookie `HttpOnly` `PF_SESSION` (`SameSite=Lax`), evitando exponer el token en `localStorage`. En escrituras con cookie exige `X-Requested-With: XMLHttpRequest` como defensa frente a CSRF.
* **Propagación de correlación (`X-Correlation-Id`)**: un filtro genera o reutiliza el identificador, lo carga en SLF4J `MDC` para que aparezca en los logs de los servicios y lo reenvía tanto en las cabeceras HTTP (capturándolo antes de `CompletableFuture.supplyAsync`) como en los headers del `ProducerRecord` de Kafka.
* **Validaciones de dominio en Java con mensajes en español**: los DTO web conservan `@Schema` (OpenAPI) y `@Size` para longitudes de columna; las reglas de negocio (rango `0` a `100`, monto no negativo, tipos permitidos en `USD`, bloqueo de actualización en `INACTIVO`) viven en el dominio.

---

## 2. Requisitos previos

* **Docker Desktop** (con Docker Compose v2) en ejecución.
* **Git** (en Windows se incluye `.gitattributes` para conservar saltos de línea `LF` en scripts `.sh`, `gradlew` y `docker-compose.yml`).
* **JDK 21** instalado localmente (opcional si solo ejecutas todo en Docker; necesario para correr `./gradlew test` fuera de contenedores).
* **Node.js 22** (opcional si deseas ejecutar Angular fuera de Docker).

---

## 3. Pasos de instalación

1. **Clonar el repositorio**:

   Ingresar a la ruta donde va a dejar su proyecto y clonar el repositorio

   ```bash
   git clone <URL_DEL_REPOSITORIO>
   ```

2. **Crear y configurar el archivo de variables de entorno `.env` a partir de `.env.example`**:

   * Abrir la consola de comandos e ir a la ruta de la raíz del proyecto "productos_financieros"
  
   * Generar archivo .env con base en .env.example:

   En PowerShell:

   ```powershell
   Copy-Item .env.example .env
   ```

   En Linux/macOS:

   ```bash
   cp .env.example .env
   ```

   Edita `.env` con las credenciales de PostgreSQL y la clave de firma JWT. Si cambias las contraseñas después del primer arranque, recrea el volumen de base de datos con `docker compose down -v` antes de volver a levantar. Ejemplo:

   ```env
   POSTGRES_DB=productos_financieros
   POSTGRES_USER=postgres
   POSTGRES_PASSWORD=Oskar*1

   PRODUCTOS_DB_USER=productos
   PRODUCTOS_DB_PASSWORD=productos*1

   SOLICITUDES_DB_USER=solicitudes
   SOLICITUDES_DB_PASSWORD=solicitudes*1

   JWT_SECRET=a7f3c91e4b820d5f6c19e3a47b28d0f591c4e6a23d7b80f14e5c2a9d6b38f012
   ```

   | Variable | Ejemplo | Para qué sirve |
   | --- | --- | --- |
   | `POSTGRES_DB` | `productos_financieros` | Nombre de la base de datos que crea `postgres:18` en su primer arranque y a la que se conectan ambos microservicios. |
   | `POSTGRES_USER` | `postgres` | Usuario administrador de PostgreSQL usado por los scripts de inicialización para crear los esquemas y roles de cada servicio. |
   | `POSTGRES_PASSWORD` | `Oskar*1` | Contraseña del usuario administrador de PostgreSQL (se aplica únicamente al inicializar un volumen vacío). |
   | `PRODUCTOS_DB_USER` | `productos` | Usuario y nombre del esquema de base de datos exclusivo del microservicio `api-productos` (`currentSchema`). |
   | `PRODUCTOS_DB_PASSWORD` | `productos*1` | Contraseña con la que `api-productos` se autentica contra PostgreSQL. |
   | `SOLICITUDES_DB_USER` | `solicitudes` | Usuario y nombre del esquema de base de datos exclusivo del microservicio `api-solicitudes` (`currentSchema`). |
   | `SOLICITUDES_DB_PASSWORD` | `solicitudes*1` | Contraseña con la que `api-solicitudes` se autentica contra PostgreSQL. |
   | `JWT_SECRET` | `a7f3c91e4b820d5f6c19e3a47b28d0f591c4e6a23d7b80f14e5c2a9d6b38f012` | Clave simétrica compartida por `api-gateway`, `api-productos` y `api-solicitudes` para firmar y validar tokens JWT con `HS256` (mínimo 32 caracteres). |

   Para pruebas locales también puedes pedirle a una IA que te genere una clave de ejemplo de al menos 32 caracteres (para producción, genérala siempre de forma local y aleatoria). Para generar un `JWT_SECRET` nuevo de 32 bytes (64 caracteres hexadecimales) en PowerShell:

   ```powershell
   \(bytes = New-Object byte[] 32 [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes(\)bytes)
   [BitConverter]::ToString(\$bytes).Replace("-", "").ToLower()
   ```

3. **Construir y levantar toda la plataforma con Docker Compose**:

   ```bash
   docker compose up -d --build
   ```

4. **Verificar que todos los contenedores estén activos**:

   ```bash
   docker compose ps
   ```

   En el primer arranque con el volumen vacío, `postgres:18` inicializa la base `productos_financieros` y ejecuta `01-init-productos.sh` y `02-init-solicitudes.sh` para crear los usuarios y esquemas `productos` y `solicitudes`.


5. **Usuarios de prueba**:

Autenticación en `POST http://localhost:8080/auth/login` (o desde `http://localhost:4200/login`):

| Usuario | Contraseña | Rol | Acciones permitidas |
| --- | --- | --- | --- |
| `admin` | `Admin*123` | `ADMIN` | Registrar, actualizar y desactivar productos; crear solicitudes |
| `asesor` | `Asesor*123` | `ASESOR` | Consultar solicitudes y aprobar solicitudes en estado `PENDIENTE` |


---

## 4. Direcciones, puertos y usuarios de prueba

| Servicio | Contenedor | Dirección externa | Acceso interno (red Docker) | Notas |
| --- | --- | --- | --- | --- |
| Frontend Angular | `frontend-angular` | `http://localhost:4200` | `http://frontend:80` | Login en `/login`, catálogo en `/producto`, solicitudes en `/solicitudes` |
| API Gateway | `api-gateway` | `http://localhost:8080` | `http://gateway:8080` | Única entrada HTTP pública hacia los microservicios |
| Microservicio de productos | `ms-productos` | Cerrado (`expose: 8081`) | `http://productos:8081` | Documentación OpenAPI/Swagger interna en `/swagger-ui.html` |
| Microservicio de solicitudes | `ms-solicitudes` | Cerrado (`expose: 8082`) | `http://solicitudes:8082` | Documentación OpenAPI/Swagger interna en `/swagger-ui.html` |
| PostgreSQL 18 | `postgres-db` | `127.0.0.1:5434` | `postgres:5432` | Mapeado `5434:5432` para evitar choques con PostgreSQL local |
| Apache Kafka | `kafka-broker` | `localhost:29092` | `kafka:9092` | Tópico `productos.desactivado` |

### Usuarios de prueba (autenticación en `POST /auth/login`)

| Usuario | Contraseña | Rol | Permisos |
| --- | --- | --- | --- |
| `admin` | `Admin*123` | `ADMIN` | Registrar, actualizar y desactivar productos; crear solicitudes |
| `asesor` | `Asesor*123` | `ASESOR` | Consultar solicitudes y aprobar solicitudes en estado `PENDIENTE` |

---

## 5. Cómo correr las pruebas automáticas

Las pruebas unitarias con **JUnit 5** y **Mockito** (`ProductoServiceTest` y `SolicitudServiceTest`, esta última simulando `ProductoCatalogoPort`) se ejecutan sin necesidad de levantar PostgreSQL ni Kafka.

En PowerShell (Windows):

```powershell
.\api-productos\gradlew.bat -p api-productos test --rerun-tasks --tests "com.novatec.apiproductos.application.service.ProductoServiceTest"
.\api-solicitudes\gradlew.bat -p api-solicitudes test --rerun-tasks --tests "com.novatec.apisolicitudes.application.service.SolicitudServiceTest"
```

En Linux/macOS:

```bash
./api-productos/gradlew -p api-productos test --rerun-tasks --tests "com.novatec.apiproductos.application.service.ProductoServiceTest"
./api-solicitudes/gradlew -p api-solicitudes test --rerun-tasks --tests "com.novatec.apisolicitudes.application.service.SolicitudServiceTest"
```

Los reportes HTML quedan en:

* `api-productos/build/reports/tests/test/index.html`
* `api-solicitudes/build/reports/tests/test/index.html`

---

## 6. Ejemplos de uso de la API (a través del Gateway en `http://localhost:8080`)

### 6.1 Iniciar sesión como `ADMIN` (guarda la cookie `HttpOnly` `PF_SESSION`)

```bash
curl -i -c cookies-admin.txt \
  -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -H "X-Requested-With: XMLHttpRequest" \
  -H "X-Correlation-Id: demo-corr-001" \
  -d '{"username":"admin","password":"Admin*123"}'
```

### 6.2 Registrar un producto (`ROLE_ADMIN`)

```bash
curl -i -b cookies-admin.txt \
  -X POST http://localhost:8080/api/v1/productos \
  -H "Content-Type: application/json" \
  -H "X-Requested-With: XMLHttpRequest" \
  -H "X-Correlation-Id: demo-corr-001" \
  -d '{
    "codigo": "AHO-COP-002",
    "nombre": "Cuenta de Ahorros Rentable",
    "tipo": "CUENTA_AHORROS",
    "descripcion": "Cuenta de ahorros en pesos colombianos sin cuota de manejo.",
    "tasaInteresAnual": 6.25,
    "montoMinimoApertura": 50000.00,
    "moneda": "COP",
    "estado": "ACTIVO"
  }'
```

### 6.3 Listar productos paginados con filtros

```bash
curl -i "http://localhost:8080/api/v1/productos?tipo=CUENTA_AHORROS&estado=ACTIVO&tasaMin=1.00&tasaMax=30.00&page=0&size=10"
```

### 6.4 Actualizar un producto (`ROLE_ADMIN`)

```bash
curl -i -b cookies-admin.txt \
  -X PUT http://localhost:8080/api/v1/productos/AHO-COP-002 \
  -H "Content-Type: application/json" \
  -H "X-Requested-With: XMLHttpRequest" \
  -d '{
    "nombre": "Cuenta de Ahorros Rentable Plus",
    "tipo": "CUENTA_AHORROS",
    "descripcion": "Cuenta de ahorros con tasa actualizada.",
    "tasaInteresAnual": 7.00,
    "montoMinimoApertura": 50000.00,
    "moneda": "COP",
    "estado": "ACTIVO"
  }'
```

### 6.5 Crear una solicitud de apertura (`ROLE_ADMIN`)

```bash
curl -i -b cookies-admin.txt \
  -X POST http://localhost:8080/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -H "X-Requested-With: XMLHttpRequest" \
  -H "X-Correlation-Id: demo-corr-002" \
  -d '{
    "numeroDocumentoCliente": "1020304050",
    "codigoProducto": "AHO-COP-002",
    "montoInicial": 150000.00,
    "moneda": "COP"
  }'
```
### 6.6 Iniciar sesión como `ASESOR` y aprobar la solicitud (`ROLE_ASESOR`)

```bash
curl -i -c cookies-asesor.txt \
  -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -H "X-Requested-With: XMLHttpRequest" \
  -d '{"username":"asesor","password":"Asesor*123"}'

curl -i -b cookies-asesor.txt \
  -X PATCH http://localhost:8080/api/v1/solicitudes/1/aprobar \
  -H "X-Requested-With: XMLHttpRequest"
```

### 6.7 Desactivar un producto (publica evento en Kafka y rechaza solicitudes pendientes)

```bash
curl -i -b cookies-admin.txt \
  -X PATCH http://localhost:8080/api/v1/productos/AHO-COP-002/desactivar \
  -H "X-Requested-With: XMLHttpRequest" \
  -H "X-Correlation-Id: demo-corr-003"
```

Para comprobar el identificador de correlación en ambos microservicios:

```bash
docker compose logs productos solicitudes | grep "demo-corr-003"
```

---

## 7. Puntos adicionales implementados

* **Arquitectura hexagonal** en `api-productos` y `api-solicitudes`.
* **Resiliencia con Resilience4j** (`TimeLimiter`, `CircuitBreaker` y `Retry`) parametrizada en `api-solicitudes/src/main/resources/application.yml`.
* **Consumidor de eventos idempotente**: `ProductoDesactivadoKafkaListener` y `SolicitudService.rechazarPendientesPorProductoDesactivado(...)` filtran únicamente por estado `PENDIENTE`, por lo que recibir el mismo evento dos veces no falla ni modifica solicitudes aprobadas o ya rechazadas.
* **API Gateway (`api-gateway`)** con Spring Cloud Gateway Server WebMVC como única entrada pública en el puerto `8080`.
* **Seguridad con Spring Security y JWT (`HS256`)** entregados en cookie `HttpOnly` (`PF_SESSION`), restringiendo la gestión de productos y creación de solicitudes a `ADMIN` y la aprobación a `ASESOR`.
* **Identificador de correlación (`X-Correlation-Id`)** propagado desde Angular → Gateway → `api-solicitudes` → `api-productos` (HTTP y headers de Kafka) e impreso en los logs vía `MDC`.
* **Documentación OpenAPI/Swagger** en los DTO y endpoints de ambos microservicios, enrutada por `api-gateway` con el servidor configurado hacia `http://localhost:8080` para probar peticiones desde el navegador sin exponer los puertos internos:
  * **Productos** (`http://localhost:8080/docs/productos/swagger-ui/index.html`): expone los endpoints para registrar, consultar por código, listar con paginación/filtros, actualizar y desactivar productos del catálogo.
  * **Solicitudes** (`http://localhost:8080/docs/solicitudes/swagger-ui/index.html`): expone los endpoints para crear solicitudes de apertura, aprobar solicitudes pendientes y consultar por identificador o por documento del cliente.
* **Frontend en Angular (`front`)** con pantalla de login, tabla de productos con creación y desactivación para `ADMIN`, y módulo de solicitudes con creación (`ADMIN`), consulta por documento y aprobación (`ASESOR`).

---

## 8. Supuestos tomados y mejoras futuras

### Supuestos tomados

* **Estados separados por contexto**: `EstadoProducto` maneja `ACTIVO` e `INACTIVO`; `EstadoSolicitud` maneja `PENDIENTE`, `APROBADA` y `RECHAZADA`.
* **Reglas de negocio en creación de solicitudes**: cuando falla una validación de negocio (producto inexistente, inactivo, moneda distinta, monto menor al mínimo o solicitud `PENDIENTE` duplicada para el mismo cliente y producto), la solicitud se persiste con HTTP `201 Created`, estado `RECHAZADA` y el `motivoRechazo` correspondiente.
* **Reactivación de productos inactivos**: un producto `INACTIVO` rechaza actualizaciones con `409 Conflict` (`ProductoInactivoException`), salvo que la misma petición `PUT` envíe `"estado": "ACTIVO"`.
* **Usuarios de demostración en memoria**: `admin` y `asesor` se almacenan con hash `BCrypt` en `JwtSessionService` dentro de `api-gateway` para evitar agregar persistencia adicional al gateway.
* **Puerto externo de PostgreSQL en `5434`**: se publica `5434:5432` para convivir sin conflictos con instalaciones locales de PostgreSQL en el puerto `5432`.
* **Versiones de plataforma**: se usó Java 21 y Spring Boot `4.2.1` (compatible con el requisito de Java 17+ y el ecosistema Spring Boot).

### Qué mejoraría con más tiempo

* Incorporar caché en `api-productos` (Spring Cache con Caffeine o Redis) con actualización/invalidación al registrar, actualizar o desactivar por código.
* Agregar pruebas de integración con **Testcontainers** (PostgreSQL y Kafka reales), reporte de cobertura con **JaCoCo** y pipeline de CI en GitHub Actions.
* Persistir usuarios y roles en un servicio de identidad dedicado o base de datos propia, añadir *refresh tokens* y activar `cookie-secure: true` detrás de TLS/HTTPS.
* Implementar el patrón *Outbox* transaccional al desactivar productos para garantizar atomicidad entre el cambio en PostgreSQL y la publicación en Kafka, además de un *Dead Letter Topic* (DLT).
* Exponer OpenAPI agregado directamente desde `api-gateway` e incluir una colección de Postman exportada en el repositorio.

## 9. Diagramas

### Arquitectura de la solución

```mermaid
flowchart LR
    U[Navegador]
    FE[front Angular 4200]
    GW[api-gateway 8080]
    PROD[api-productos 8081]
    SOL[api-solicitudes 8082]
    KAFKA[Kafka productos.desactivado]
    PGP[(PostgreSQL esquema productos)]
    PGS[(PostgreSQL esquema solicitudes)]

    U --> FE
    U --> GW
    FE --> GW
    GW --> PROD
    GW --> SOL
    SOL --> PROD
    PROD --> KAFKA
    KAFKA --> SOL
    PROD --> PGP
    SOL --> PGS
```

### Diagrama de secuencia

```mermaid
sequenceDiagram
    actor U as Usuario
    participant FE as front
    participant GW as api-gateway
    participant SOL as api-solicitudes
    participant PROD as api-productos
    participant K as Kafka

    U->>FE: Login
    FE->>GW: POST /auth/login
    GW-->>FE: 200 OK Cookie PF_SESSION

    U->>FE: Crear solicitud
    FE->>GW: POST /api/v1/solicitudes
    GW->>SOL: POST /api/v1/solicitudes con Bearer JWT
    SOL->>PROD: GET /api/v1/productos/codigo
    PROD-->>SOL: 200 OK
    SOL-->>GW: 201 Created PENDIENTE
    GW-->>FE: 201 Created

    U->>FE: Aprobar solicitud
    FE->>GW: PATCH /api/v1/solicitudes/id/aprobar
    GW->>SOL: PATCH /api/v1/solicitudes/id/aprobar
    SOL-->>GW: 200 OK APROBADA
    GW-->>FE: 200 OK

    U->>FE: Desactivar producto
    FE->>GW: PATCH /api/v1/productos/codigo/desactivar
    GW->>PROD: PATCH /api/v1/productos/codigo/desactivar
    PROD->>K: Evento codigoProducto
    PROD-->>GW: 200 OK INACTIVO
    K-->>SOL: Evento codigoProducto
    SOL->>SOL: Rechaza solicitudes PENDIENTE
```

