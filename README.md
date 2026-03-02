# Sistema de Gestión de Franquicias

API reactiva desarrollada con Spring Boot para la gestión completa de franquicias, sucursales y productos. El sistema permite crear y administrar franquicias, gestionar sus sucursales y controlar el inventario de productos con actualizaciones en tiempo real del stock.

## Stack Tecnológico

- **Java 21** - Lenguaje de programación
- **Spring Boot 3.5.11** - Framework de aplicación
- **Spring WebFlux** - Framework reactivo para APIs REST
- **Spring Data R2DBC** - Acceso reactivo a bases de datos relacionales
- **PostgreSQL 16** - Base de datos relacional
- **Flyway** - Herramienta de migración de base de datos
- **Docker & Docker Compose** - Contenedorización y orquestación
- **Maven** - Gestión de dependencias y construcción
- **Lombok** - Reducción de boilerplate
- **Jakarta Validation** - Validación de datos

## Arquitectura

El proyecto sigue una arquitectura por capas con separación clara de responsabilidades, aplicando principios SOLID y un enfoque reactivo end-to-end.

### Capas de la Aplicación

```
┌─────────────────────────────────────┐
│         API Layer                    │
│  (Handlers + Routes)                 │
│  - Manejo de requests HTTP           │
│  - Validación de entrada             │
│  - Transformación de respuestas      │
└─────────────────────────────────────┘
              ↓
┌─────────────────────────────────────┐
│      Service Layer                   │
│  (Lógica de Negocio)                │
│  - Reglas de negocio                │
│  - Orquestación de operaciones      │
│  - Manejo de transacciones          │
└─────────────────────────────────────┘
              ↓
┌─────────────────────────────────────┐
│    Repository Layer                 │
│  (Acceso a Datos)                   │
│  - Spring Data R2DBC                │
│  - Queries personalizadas           │
│  - DatabaseClient para queries      │
│    complejas                        │
└─────────────────────────────────────┘
              ↓
┌─────────────────────────────────────┐
│    Domain Layer                     │
│  (Modelos de Dominio)               │
│  - Entidades                        │
│  - DTOs                             │
│  - Value Objects                    │
└─────────────────────────────────────┘
```

### Principios Aplicados

- **Separación de Responsabilidades**: Cada capa tiene una responsabilidad única y bien definida
- **Programación Reactiva**: Todo el flujo es no bloqueante usando `Mono` y `Flux` de Project Reactor
- **Inversión de Dependencias**: Las capas superiores dependen de abstracciones, no de implementaciones
- **Transaccionalidad**: Las operaciones críticas están envueltas en transacciones reactivas
- **Versionamiento de Base de Datos**: Flyway gestiona automáticamente las migraciones

### Estructura del Proyecto

```
src/main/java/com/franquicias/franquicia/
├── FranquiciaApplication.java         # Clase principal Spring Boot
├── config/
│   └── R2dbcTxConfig.java             # Configuración transaccional R2DBC
├── api/
│   ├── dto/                           # Data Transfer Objects
│   │   ├── AddBranchRequest.java
│   │   ├── AddProductRequest.java
│   │   ├── FranchiseRequest.java
│   │   ├── FranchiseResponse.java
│   │   ├── IdResponse.java
│   │   ├── TopStockProductResponse.java
│   │   ├── UpdateNameRequest.java
│   │   └── UpdateStockRequest.java
│   ├── handler/                       # Handlers WebFlux
│   │   ├── BranchHandler.java
│   │   ├── FranchiseHandler.java
│   │   ├── HealthHandler.java
│   │   └── ProductHandler.java
│   └── routes/                        # Definición de rutas
│       ├── BranchRoutes.java
│       ├── FranchiseRoutes.java
│       ├── HealthRoutes.java
│       └── ProductRoutes.java
├── domain/
│   └── model/                         # Modelos de dominio
│       ├── Branch.java
│       ├── Franchise.java
│       └── Product.java
├── repository/                        # Repositorios R2DBC
│   ├── BranchRepository.java
│   ├── FranchiseRepository.java
│   ├── ProductRepository.java
│   └── TopStockProductQuery.java     # Query Object para queries complejas
└── service/                          # Lógica de negocio
    ├── BranchService.java
    ├── FranchiseService.java
    └── ProductService.java
```

## Modelo de Datos

El sistema gestiona tres entidades principales relacionadas jerárquicamente:

### Tabla `franchise`

Almacena la información de las franquicias.

```sql
CREATE TABLE franchise (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version INT NOT NULL DEFAULT 0
);
```

**Constraints:**
- `UNIQUE(name)` - Garantiza nombres únicos de franquicias
- `version` - Campo para optimistic locking

**Índices:**
- `idx_franchise_name` - Índice sobre `name` para búsquedas rápidas

### Tabla `branch`

Representa las sucursales pertenecientes a una franquicia.

```sql
CREATE TABLE branch (
    id UUID PRIMARY KEY,
    franchise_id UUID NOT NULL,
    name VARCHAR(120) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_branch_franchise FOREIGN KEY (franchise_id) 
        REFERENCES franchise(id) ON DELETE CASCADE,
    CONSTRAINT uk_branch_franchise_name UNIQUE(franchise_id, name)
);
```

**Constraints:**
- `FOREIGN KEY (franchise_id)` - Relación con `franchise`
- `UNIQUE(franchise_id, name)` - Nombre único por franquicia
- `ON DELETE CASCADE` - Eliminación en cascada

**Índices:**
- `idx_branch_franchise_id` - Índice sobre `franchise_id` para joins eficientes

### Tabla `product`

Gestiona los productos de cada sucursal con su stock.

```sql
CREATE TABLE product (
    id UUID PRIMARY KEY,
    branch_id UUID NOT NULL,
    name VARCHAR(120) NOT NULL,
    stock INT NOT NULL CHECK (stock >= 0),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_product_branch FOREIGN KEY (branch_id) 
        REFERENCES branch(id) ON DELETE CASCADE,
    CONSTRAINT uk_product_branch_name UNIQUE(branch_id, name)
);
```

**Constraints:**
- `FOREIGN KEY (branch_id)` - Relación con `branch`
- `UNIQUE(branch_id, name)` - Nombre único por sucursal
- `CHECK (stock >= 0)` - Validación de stock no negativo
- `ON DELETE CASCADE` - Eliminación en cascada

**Índices:**
- `idx_product_branch_id` - Índice sobre `branch_id`
- `idx_product_branch_stock_desc` - Índice compuesto sobre `(branch_id, stock DESC)` para queries de top stock

## Endpoints Implementados

### Health Check

Verifica el estado de la aplicación.

```bash
curl -X GET http://localhost:8080/health
```

**Respuesta 200:**
```json
{
  "status": "UP"
}
```

### Crear Franquicia

Crea una nueva franquicia en el sistema.

```bash
curl -X POST http://localhost:8080/franchises \
  -H "Content-Type: application/json" \
  -d '{
    "name": "McDonalds"
  }'
```

**Respuesta 201:**
```json
{
  "id": "3cdf583f-4625-4426-846d-0dc435688656"
}
```

**Errores:**
- `400` - Validación fallida (nombre vacío o excede 120 caracteres)
- `409` - Conflicto (ya existe una franquicia con ese nombre)

### Actualizar Nombre de Franquicia

Actualiza el nombre de una franquicia existente.

```bash
curl -X PATCH http://localhost:8080/franchises/{franchiseId}/name \
  -H "Content-Type: application/json" \
  -d '{
    "name": "McDonalds Actualizado"
  }'
```

**Respuesta 200:**
```json
{
  "id": "3cdf583f-4625-4426-846d-0dc435688656"
}
```

**Errores:**
- `400` - Validación fallida
- `404` - Franquicia no encontrada
- `409` - Conflicto (nombre duplicado)

### Agregar Sucursal

Crea una nueva sucursal para una franquicia.

```bash
curl -X POST http://localhost:8080/franchises/{franchiseId}/branches \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Sucursal Centro"
  }'
```

**Respuesta 201:**
```json
{
  "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
}
```

**Errores:**
- `400` - Validación fallida
- `404` - Franquicia no encontrada
- `409` - Conflicto (ya existe una sucursal con ese nombre en la franquicia)

### Actualizar Nombre de Sucursal

Actualiza el nombre de una sucursal.

```bash
curl -X PATCH http://localhost:8080/branches/{branchId}/name \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Sucursal Centro Actualizada"
  }'
```

**Respuesta 200:**
```json
{
  "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
}
```

**Errores:**
- `400` - Validación fallida
- `404` - Sucursal no encontrada
- `409` - Conflicto (nombre duplicado en la misma franquicia)

### Agregar Producto

Registra un nuevo producto en una sucursal con stock inicial.

```bash
curl -X POST http://localhost:8080/branches/{branchId}/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Coca Cola 500ml",
    "stock": 50
  }'
```

**Respuesta 201:**
```json
{
  "id": "f1e2d3c4-b5a6-7890-1234-567890abcdef"
}
```

**Errores:**
- `400` - Validación fallida (nombre vacío, stock negativo)
- `404` - Sucursal no encontrada
- `409` - Conflicto (ya existe un producto con ese nombre en la sucursal)

### Eliminar Producto

Elimina un producto de una sucursal.

```bash
curl -X DELETE http://localhost:8080/branches/{branchId}/products/{productId}
```

**Respuesta 204** - No Content

**Errores:**
- `404` - Sucursal o producto no encontrado

### Actualizar Stock de Producto

Modifica el stock disponible de un producto.

```bash
curl -X PATCH http://localhost:8080/products/{productId}/stock \
  -H "Content-Type: application/json" \
  -d '{
    "stock": 75
  }'
```

**Respuesta 200:**
```json
{
  "id": "f1e2d3c4-b5a6-7890-1234-567890abcdef"
}
```

**Errores:**
- `400` - Validación fallida (stock negativo)
- `404` - Producto no encontrado

### Actualizar Nombre de Producto

Actualiza el nombre de un producto.

```bash
curl -X PATCH http://localhost:8080/products/{productId}/name \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Coca Cola 500ml Actualizada"
  }'
```

**Respuesta 200:**
```json
{
  "id": "f1e2d3c4-b5a6-7890-1234-567890abcdef"
}
```

**Errores:**
- `400` - Validación fallida
- `404` - Producto no encontrado
- `409` - Conflicto (nombre duplicado en la misma sucursal)

### Top Productos por Stock por Sucursal

Obtiene el producto con mayor stock de cada sucursal de una franquicia.

```bash
curl -X GET http://localhost:8080/franchises/{franchiseId}/branches/top-stock-products
```

**Respuesta 200:**
```json
[
  {
    "branchId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "branchName": "Sucursal Centro",
    "productId": "f1e2d3c4-b5a6-7890-1234-567890abcdef",
    "productName": "Coca Cola 500ml",
    "stock": 75
  },
  {
    "branchId": "b2c3d4e5-f6a7-8901-bcde-f12345678901",
    "branchName": "Sucursal Norte",
    "productId": "a2b3c4d5-e6f7-8901-2345-678901abcdef",
    "productName": "Pepsi 500ml",
    "stock": 60
  }
]
```

**Nota:** Las sucursales sin productos no aparecen en la respuesta.

**Errores:**
- `404` - Franquicia no encontrada

## Cómo Ejecutar Localmente

### Requisitos Previos

- Java 21 instalado y configurado
- Maven 3.9+ instalado
- PostgreSQL 16 corriendo (localmente o en Docker)

### Configuración de Variables de Entorno

El proyecto utiliza variables de entorno con valores por defecto. Puedes configurarlas o usar los valores predeterminados:

```bash
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=franquicia
export DB_USER=postgres
export DB_PASSWORD=postgres
```

En Windows (PowerShell):
```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="5432"
$env:DB_NAME="franquicia"
$env:DB_USER="postgres"
$env:DB_PASSWORD="postgres"
```

### Paso 1: Iniciar PostgreSQL

Si no tienes PostgreSQL corriendo, puedes usar Docker:

```bash
docker run -d \
  --name postgres-local \
  -e POSTGRES_DB=franquicia \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:16
```

### Paso 2: Ejecutar la Aplicación

**Linux/Mac:**
```bash
./mvnw clean spring-boot:run
```

**Windows:**
```powershell
.\mvnw.cmd clean spring-boot:run
```

### Paso 3: Verificar que Funciona

```bash
curl http://localhost:8080/health
```

respuesta:
```json
{"status":"UP"}
```

## Ejecución con Docker Compose

La forma más sencilla de ejecutar todo el stack es usando Docker Compose.

### Iniciar los Servicios

```bash
docker compose up --build
```

Este comando:
1. Construye la imagen de la aplicación usando el Dockerfile multi-stage
2. Inicia el contenedor de PostgreSQL
3. Espera a que PostgreSQL esté saludable
4. Inicia la aplicación Spring Boot
5. Ejecuta automáticamente las migraciones Flyway

### Verificar los Servicios

```bash
# Ver logs de la aplicación
docker logs franquicia-app

# Ver logs de la base de datos
docker logs franquicia-db

# Verificar estado de los contenedores
docker ps
```

### Detener los Servicios

```bash
docker compose down
```

Para eliminar también los volúmenes (y por tanto los datos):

```bash
docker compose down -v
```

## Migraciones Flyway

Flyway gestiona automáticamente el versionamiento del esquema de base de datos. Las migraciones se ejecutan automáticamente al iniciar la aplicación.

### Ubicación de Migraciones

Las migraciones se encuentran en `src/main/resources/db/migration/` y siguen el patrón de nomenclatura:

- `V{version}__{descripción}.sql`

### Migraciones Actuales

- **V1__init.sql** - Crea la tabla `franchise` con sus índices y constraints
- **V2__branch_product.sql** - Crea las tablas `branch` y `product` con sus relaciones, constraints e índices

### Comportamiento

- Las migraciones se ejecutan en orden secuencial
- Si una migración falla, la aplicación no inicia
- Flyway registra las migraciones ejecutadas en la tabla `flyway_schema_history`
- `baseline-on-migrate: true` permite trabajar con bases de datos existentes

### Ejecutar Migraciones Manualmente

Si necesitas ejecutar migraciones sin iniciar la aplicación:

```bash
./mvnw flyway:migrate
```

### Manejo de Errores

Los errores se manejan de forma consistente:
- `400 Bad Request` - Validación fallida o datos inválidos
- `404 Not Found` - Recurso no encontrado
- `409 Conflict` - Violación de constraints de unicidad
- `500 Internal Server Error` - Errores inesperados del servidor

## Compilación

Para compilar el proyecto sin ejecutar tests:

```bash
./mvnw clean package -DskipTests
```

El JAR ejecutable se generará en `target/franquicia-0.0.1-SNAPSHOT.jar`.

Para ejecutarlo:

```bash
java -jar target/franquicia-0.0.1-SNAPSHOT.jar
```

## Licencia

Este proyecto es de uso interno.
