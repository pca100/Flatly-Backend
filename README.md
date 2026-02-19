# Flatly Backend

> Servicio backend para la gestión de pisos compartidos, gastos y convivencia entre estudiantes y propietarios.

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.21-purple?logo=kotlin)](https://kotlinlang.org/)
[![Ktor](https://img.shields.io/badge/Ktor-3.3.3-blue?logo=ktor)](https://ktor.io/)
[![Exposed](https://img.shields.io/badge/Exposed-0.52.0-green)](https://github.com/JetBrains/Exposed)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-orange?logo=mysql)](https://www.mysql.com/)
[![Docker](https://img.shields.io/badge/Docker-Compose-blue?logo=docker)](https://www.docker.com/)

---

## Tabla de Contenidos

- [Descripción del Proyecto](#descripción-del-proyecto)
- [Equipo de Desarrollo](#equipo-de-desarrollo)
- [Introducción Teórica](#introducción-teórica)
- [Tecnologías y Stack](#tecnologías-y-stack)
- [Arquitectura e Infraestructura](#arquitectura-e-infraestructura)
- [Modelo de Datos](#modelo-de-datos)
- [Configuración y Puesta en Marcha](#configuración-y-puesta-en-marcha)
- [Documentación de la API](#documentación-de-la-api)
- [Gestión de Respuestas y Errores](#gestión-de-respuestas-y-errores)
- [Seguridad y Autenticación](#seguridad-y-autenticación)
- [Conexión con la App Cliente](#conexión-con-la-app-cliente)
- [Conclusiones](#conclusiones)

---

## Descripción del Proyecto

**Flatly** es una aplicación diseñada para facilitar la convivencia, la búsqueda de piso y el control de gastos compartidos entre estudiantes y propietarios. El sistema se divide en dos módulos funcionales principales:

**Módulo de búsqueda de pisos:** Permite a los estudiantes explorar, filtrar y guardar propiedades públicadas por propietarios registrados. Los propietarios pueden públicar sus viviendas, adjuntar imágenes, etiquetarlas con características y gestiónar su disponibilidad.

**Módulo de gestión de gastos:** Permite a los miembros de un hogar compartido registrar y dividir los gastos del piso (alquiler, luz, agua, internet, etc.), consultar estadísticas de consumo y recibir recordatorios de vencimiento.

Este repositorio contiene exclusivamente el backend de la aplicación, desarrollado como parte del módulo de **Acceso a Datos** del ciclo formativo de 2º DAM (curso 2025-2026).

---

## Equipo de Desarrollo

| Nombre |
|---|
| Saúl Perez |
| Pablo Conejos |
| Alejandro Bono |
| Paula Benlloch |
| Hugo Catalán |

**Módulo:** Acceso a Datos  
**Curso y grupo:** 2025-2026 — 2º DAM

---

## Introducción Teórica

### ORM y Exposed

Un ORM (Object-Relational Mapper) es una capa de abstracción que permite interactuar con una base de datos relacional utilizando objetos del lenguaje de programación en lugar de sentencias SQL directas. En este proyecto se utiliza **Exposed**, el ORM oficial de JetBrains para Kotlin.

Frente a las consultas JDBC tradicionales, Exposed ofrece varias ventajas significativas: el código es más seguro frente a inyecciones SQL ya que las consultas se construyen de forma tipada, la refactorización es más sencilla al tratarse de código Kotlin puro, y la gestión de transacciones queda encapsulada de forma declarativa. Exposed ofrece dos APIs: la DSL (para consultas declarativas) y la DAO (para trabajo orientado a objetos), pudiendo combinarse según la necesidad.

### Modelado de Datos

Un esquema bien diseñado garantiza la **integridad referencial** (ninguna fila puede referenciar un dato que no existe) y la **normalización** (evitar redundancia de datos y anomalías de actualización). En Flatly, el modelo sigue la tercera forma normal: cada tabla representa una única entidad, los atributos dependen exclusivamente de la clave primaria, y las relaciones N:M se resuelven mediante tablas intermedias con claves primarias compuestas (`property_tags`, `favorites`, `household_members`, `bill_splits`).

### Arquitectura API REST y Ktor

Una API REST expone recursos a traves del protocolo HTTP utilizando sus metodos semánticos: `GET` para lectura, `POST` para creación, `PUT`/`PATCH` para actualización y `DELETE` para eliminación. Las respuestas se codifican en JSON, lo que permite el consumo desde cualquier plataforma cliente.

**Ktor** es un framework asíncrono para servidores HTTP escrito en Kotlin y basado en corrutinas. La asincronía es clave en servidores modernos: permite atender miles de peticiónes concurrentes sin bloquear hilos del sistema operativo, lo que reduce el consumo de recursos y mejora la escalabilidad.

El patrón de diseño aplicado es **MVC** (Modelo-Vista-Controlador) adaptado al contexto backend: el Modelo son las tablas Exposed y los DTOs, la Vista es la representación JSON de los recursos, y el Controlador son las rutas Ktor que coordinan la lógica de negocio.

---

## Tecnologías y Stack

### Backend

- **Lenguaje:** Kotlin 2.2.21
- **Framework Web:** Ktor 3.3.3
- **ORM:** Exposed 0.52.0
- **Base de Datos:** MySQL 8.0 (AWS RDS en producción)
- **Hashing de Contraseñas:** jBCrypt 0.4

### Infraestructura

- **Contenedorización:** Docker y Docker Compose
- **Red de Pruebas:** Radmin VPN
- **Hosting de Base de Datos:** AWS RDS

### Frontend (repositorio separado)

- **Framework:** Angular / TypeScript
- **Plataformás:** Web y Móvil

### Dependencias principales (`build.gradle.kts`)

```kotlin
// Ktor Server
implementation("io.ktor:ktor-server-core")
implementation("io.ktor:ktor-server-netty")
implementation("io.ktor:ktor-server-content-negotiation")
implementation("io.ktor:ktor-serialization-kotlinx-json")
implementation("io.ktor:ktor-server-auth")
implementation("io.ktor:ktor-server-sessions")

// Exposed ORM
implementation("org.jetbrains.exposed:exposed-core:0.52.0")
implementation("org.jetbrains.exposed:exposed-jdbc:0.52.0")
implementation("org.jetbrains.exposed:exposed-java-time:0.52.0")

// Base de Datos
implementation("mysql:mysql-connector-java:8.0.29")

// Seguridad
implementation("org.mindrot:jbcrypt:0.4")

// Cliente HTTP (Firebase)
implementation("io.ktor:ktor-client-core")
implementation("io.ktor:ktor-client-cio")
```

### Generación del ejecutable (ShadowJar)

El proyecto utiliza el plugin `shadow` de Gradle para generar un JAR ejecutable autocontenido (fat JAR) con todas las dependencias incluidas:

```bash
./gradlew shadowJar
# Genera: build/libs/flatly-backend-all.jar
java -jar build/libs/flatly-backend-all.jar
```

---

## Arquitectura e Infraestructura

### Arquitectura Modular por Capas

El código esta organizado en cuatro capas bien diferenciadas:

```
src/
├── data/
│   ├── tables/         # Definicion de tablas Exposed (DSL)
│   └── dao/            # Operaciones CRUD sobre la base de datos
├── domain/
│   └── dto/            # Data Transfer Objects serializables (JSON)
├── service/            # Logica de negocio, validaciones y calculos
└── routes/             # Controladores: definicion de endpoints Ktor
```

- **Capa de Datos (DAO):** Toda interaccion con la base de datos pasa por Exposed. Ninguna ruta accede directamente a la BD.
- **Capa de Dominio (DTO):** Clases de datos serializables que definen la estructura de los JSON de entrada y salida.
- **Capa de Servicio:** Contiene la lógica de negocio (validaciones de rol, calculos de reparto, reglas de acceso).
- **Controladores (Routes):** Definen los endpoints y delegan la lógica al servicio correspondiente.

### Entorno Docker

El despliegue local se gestióna mediante dos contenedores coordinados con Docker Compose:

| Contenedor | Imagen | Puerto | Descripción |
|---|---|---|---|
| `api-backend` | Custom Dockerfile | 8080 | Servidor Ktor |
| `mysql_db` | mysql:8.0 | 3306 | Base de datos MySQL |

### Diagrama de Arquitectura

```
┌─────────────────────────────────────────────────────────────┐
│                      Docker Compose                          │
│                                                               │
│   ┌─────────────────────┐        ┌─────────────────────┐   │
│   │    api-backend       │ ──────▶│      mysql_db        │   │
│   │    (Ktor / Netty)   │        │    (MySQL 8.0)       │   │
│   │    Puerto: 8080      │        │    Puerto: 3306      │   │
│   └─────────────────────┘        └─────────────────────┘   │
│                │                           │                  │
│                └───────────────────────────┘                  │
│                     Network: app_network                      │
└─────────────────────────────────────────────────────────────┘
          │
          ▼
    App Cliente (Flutter)
    via Radmin VPN (desarrollo) / AWS RDS (produccion)
```

### Conexión mediante Radmin VPN

Para las pruebas de integración con el cliente Angular, se utiliza Radmin VPN. El contenedor del backend es accesible mediante la IP asignada por la VPN, permitiendo que dispositivos externos en la misma red virtual consuman la API sin necesidad de configuraciónes complejas ni despliegues en la nube durante el desarrollo.

---

## Modelo de Datos

### Esquema Relacional

El modelo cuenta con 10 tablas que cubren las dos areas funcionales de la aplicación: búsqueda de pisos y gestión de gastos compartidos.

| Tabla | Descripción | Relaciones |
|---|---|---|
| `users` | Usuarios del sistema (estudiantes, propietarios, admins) | Origen de la mayoría de relaciones |
| `properties` | Pisos públicados por propietarios | N:1 con `users` |
| `tags` | Etiquetas descriptivas (ascensor, terraza...) | N:M con `properties` via `property_tags` |
| `property_tags` | Tabla intermedia piso-etiqueta | FK a `properties` y `tags` |
| `favorites` | Pisos guardados por estudiantes | N:M entre `users` y `properties` |
| `property_images` | Imágenes asociadas a cada piso | N:1 con `properties` |
| `households` | Grupos de convivencia compartida | FK a `users` y opcionalmente a `properties` |
| `household_members` | Miembros de cada hogar | N:M entre `households` y `users` |
| `bills` | Gastos registrados en un hogar | N:1 con `households` |
| `bill_splits` | Reparto de cada gasto entre usuarios | N:M entre `bills` y `users` |

### Script SQL completo (`init.sql`)

```sql
-- ==============================
-- CREACION BASE DE DATOS
-- ==============================

CREATE DATABASE IF NOT EXISTS app_pisos_gastos
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE app_pisos_gastos;

-- 1) USERS
CREATE TABLE users (
  id            BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  role          ENUM('STUDENT','OWNER','ADMIN') NOT NULL,
  name          VARCHAR(120) NOT NULL,
  email         VARCHAR(180) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NULL,
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  phone         VARCHAR(20) NULL,
  avatar_url    VARCHAR(255) NULL
) ENGINE=InnoDB;

-- 2) PROPERTIES
CREATE TABLE properties (
  id                BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  owner_id          BIGINT UNSIGNED NOT NULL,
  title             VARCHAR(150) NOT NULL,
  description       TEXT NULL,
  price_month       DECIMAL(10,2) NOT NULL,
  city              VARCHAR(80) NOT NULL,
  zone              VARCHAR(120) NOT NULL,
  rooms             TINYINT UNSIGNED NOT NULL,
  expenses_included BOOLEAN NOT NULL DEFAULT 0,
  created_at        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  latitude          DECIMAL(10,8) NULL,
  longitude         DECIMAL(11,8) NULL,
  address           VARCHAR(255) NULL,
  is_available      BOOLEAN NOT NULL DEFAULT TRUE,
  bathrooms         INT NOT NULL DEFAULT 1,
  square_meters     INT NULL,
  is_furnished      BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT fk_properties_owner
    FOREIGN KEY (owner_id) REFERENCES users(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_properties_city_zone_price ON properties (city, zone, price_month);
CREATE INDEX idx_properties_owner           ON properties (owner_id);
CREATE INDEX idx_properties_location        ON properties (latitude, longitude);

-- 3) TAGS
CREATE TABLE tags (
  id   BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(60) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- 4) PROPERTY_TAGS
CREATE TABLE property_tags (
  property_id BIGINT UNSIGNED NOT NULL,
  tag_id      BIGINT UNSIGNED NOT NULL,
  PRIMARY KEY (property_id, tag_id),
  CONSTRAINT fk_property_tags_property
    FOREIGN KEY (property_id) REFERENCES properties(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_property_tags_tag
    FOREIGN KEY (tag_id) REFERENCES tags(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_property_tags_tag ON property_tags (tag_id);

-- 5) FAVORITES
CREATE TABLE favorites (
  user_id     BIGINT UNSIGNED NOT NULL,
  property_id BIGINT UNSIGNED NOT NULL,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, property_id),
  CONSTRAINT fk_favorites_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_favorites_property
    FOREIGN KEY (property_id) REFERENCES properties(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_favorites_property ON favorites (property_id);

-- 5b) PROPERTY_IMAGES
CREATE TABLE property_images (
  id          BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  property_id BIGINT UNSIGNED NOT NULL,
  url         VARCHAR(255) NOT NULL,
  order_index INT NOT NULL DEFAULT 0,
  is_main     BOOLEAN NOT NULL DEFAULT FALSE,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_property_images_property
    FOREIGN KEY (property_id) REFERENCES properties(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_property_images_property ON property_images (property_id);

-- 6) HOUSEHOLDS
CREATE TABLE households (
  id          BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  name        VARCHAR(120) NOT NULL,
  created_by  BIGINT UNSIGNED NOT NULL,
  property_id BIGINT UNSIGNED NULL,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_households_created_by
    FOREIGN KEY (created_by) REFERENCES users(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_households_property
    FOREIGN KEY (property_id) REFERENCES properties(id)
    ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_households_created_by ON households (created_by);
CREATE INDEX idx_households_property   ON households (property_id);

-- 7) HOUSEHOLD_MEMBERS
CREATE TABLE household_members (
  household_id BIGINT UNSIGNED NOT NULL,
  user_id      BIGINT UNSIGNED NOT NULL,
  joined_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (household_id, user_id),
  CONSTRAINT fk_household_members_household
    FOREIGN KEY (household_id) REFERENCES households(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_household_members_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_household_members_user ON household_members (user_id);

-- 8) BILLS
CREATE TABLE bills (
  id           BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  household_id BIGINT UNSIGNED NOT NULL,
  type         ENUM('RENT','ELECTRICITY','WATER','INTERNET','OTHER') NOT NULL,
  amount_total DECIMAL(10,2) NOT NULL,
  period_year  SMALLINT UNSIGNED NOT NULL,
  period_month TINYINT UNSIGNED NOT NULL,
  due_date     DATE NULL,
  created_by   BIGINT UNSIGNED NOT NULL,
  created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  status       ENUM('pending','paid','overdue') NOT NULL DEFAULT 'pending',
  CONSTRAINT chk_bills_period_month CHECK (period_month BETWEEN 1 AND 12),
  CONSTRAINT fk_bills_household
    FOREIGN KEY (household_id) REFERENCES households(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_bills_created_by
    FOREIGN KEY (created_by) REFERENCES users(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_bills_household_period ON bills (household_id, period_year, period_month);

-- 9) BILL_SPLITS
CREATE TABLE bill_splits (
  bill_id BIGINT UNSIGNED NOT NULL,
  user_id BIGINT UNSIGNED NOT NULL,
  amount  DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (bill_id, user_id),
  CONSTRAINT fk_bill_splits_bill
    FOREIGN KEY (bill_id) REFERENCES bills(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_bill_splits_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_bill_splits_user ON bill_splits (user_id);
```

---

## Configuración y Puesta en Marcha

### Requisitos previos

- Docker y Docker Compose instalados
- Git

### Pasos de instalación

**1. Clonar el repositorio:**

```bash
git clone https://github.com/tu-org/flatly-backend.git
cd flatly-backend
```

**2. Configurar variables de entorno:**

Crear un archivo `.env` en la raíz del proyecto:

```env
DB_HOST=mysql_db
DB_PORT=3306
DB_NAME=app_pisos_gastos
DB_USER=root
DB_PASSWORD=${DB_PASSWORD}
```

**3. Construir y desplegar con Docker:**

```bash
docker-compose up --build -d
```

El script `init.sql` se ejecuta automáticamente al crear el contenedor de MySQL por primera vez.

**4. Verificar que los servicios estan activos:**

```bash
docker-compose ps
```

Salida esperada:

```
NAME            IMAGE             STATUS
api-backend     flatly-backend    Up
mysql_db        mysql:8.0         Up
```

**5. Comprobar los logs del backend:**

```bash
docker-compose logs -f api-backend
```

Salida esperada:

```
Conexion establecida con exito en mysql_db
Base de datos respondiendo correctamente
Application started in 0.303 seconds.
Responding at http://0.0.0.0:8080
```

### Scripts de utilidad

**Windows (`actualizar.bat`):**

```batch
@echo off
echo [1/3] Actualizando desde GitHub...
git pull origin master

echo [2/3] Deteniendo contenedores...
docker-compose down

echo [3/3] Compilando y levantando...
docker-compose up -d --build

if %ERRORLEVEL% NEQ 0 (
    echo ERROR: La compilacion ha fallado.
) else (
    echo Servidor listo en http://localhost:8080
)
pause
```

**Linux / macOS (`deploy.sh`):**

```bash
#!/bin/bash
git pull origin main
docker-compose up -d --build
```

---

## Documentación de la API

Todas las rutas protegidas requieren una sesión activa mediante Cookie (`USER_SESSION`). Las rutas públicas se indican explicitamente.

La base URL en desarrollo local es `http://localhost:8080`.

---

### Módulo de Autenticación (`/users/auth`)

| Método | Ruta | Descripción | Auth requerida |
|---|---|---|---|
| POST | `/users/auth/register` | Registro de nuevo usuario | No |
| POST | `/users/auth/login` | Inicio de sesión | No |
| POST | `/users/auth/logout` | Cierre de sesión | Si |
| GET | `/users/auth/me` | Datos del usuario autenticado | Si |

#### POST `/users/auth/register`

**Cuerpo de la petición:**
```json
{
  "email": "alumno@ejemplo.com",
  "password": "********",
  "name": "Juan Garcia"
}
```

**Respuesta 201 Created:**
```json
{
  "id": 1,
  "email": "alumno@ejemplo.com",
  "name": "Juan Garcia",
  "role": "STUDENT",
  "createdAt": "2026-02-09T10:00:00"
}
```

#### POST `/users/auth/login`

**Cuerpo de la petición:**
```json
{
  "email": "alumno@ejemplo.com",
  "password": "********"
}
```

**Respuesta 200 OK:**
```json
{
  "message": "Login correcto",
  "user": {
    "id": 1,
    "email": "alumno@ejemplo.com",
    "name": "Juan Garcia",
    "role": "STUDENT"
  }
}
```

La cookie `USER_SESSION` se establece automáticamente en la respuesta.

---

### Módulo de Propiedades (`/properties`)

| Método | Ruta | Descripción | Auth requerida |
|---|---|---|---|
| GET | `/properties` | Listar propiedades con filtros opcionales | No |
| GET | `/properties/{id}` | Ver detalle de una propiedad | No |
| POST | `/properties` | Publicar nueva propiedad | Si (OWNER) |
| PUT | `/properties/{id}` | Actualizar propiedad propia | Si (OWNER) |
| DELETE | `/properties/{id}` | Eliminar propiedad propia | Si (OWNER) |
| POST | `/properties/{id}/images` | Subir imagen a una propiedad | Si (OWNER) |
| GET | `/properties/{id}/tags` | Ver etiquetas de una propiedad | No |
| POST | `/properties/{id}/tags` | Añadir etiquetas a una propiedad | Si (OWNER) |

#### GET `/properties`

**Parámetros de consulta opcionales:**

| Parámetro | Tipo | Ejemplo |
|---|---|---|
| `city` | String | `Valencia` |
| `zone` | String | `Benimaclet` |
| `minPrice` | Decimal | `300` |
| `maxPrice` | Decimal | `700` |
| `rooms` | Integer | `3` |
| `furnished` | Boolean | `true` |

**Respuesta 200 OK:**
```json
[
  {
    "id": 5,
    "ownerId": 2,
    "title": "Atico luminoso cerca de la Universidad",
    "description": "4 habitaciones, 2 baños, totalmente amueblado.",
    "priceMonth": 450.00,
    "city": "Valencia",
    "zone": "Benimaclet",
    "rooms": 4,
    "bathrooms": 2,
    "squareMeters": 110,
    "expensesIncluded": true,
    "isFurnished": true,
    "isAvailable": true,
    "address": "Calle Universidad 15",
    "latitude": 39.4813,
    "longitude": -0.3486,
    "createdAt": "2026-01-15T09:30:00",
    "tags": ["ascensor", "terraza"],
    "images": [
      { "url": "https://bucket.s3.amazonaws.com/pisos/5/main.jpg", "isMain": true }
    ]
  }
]
```

#### POST `/properties`

**Cuerpo de la petición:**
```json
{
  "title": "Atico luminoso cerca de la Universidad",
  "description": "4 habitaciones, 2 baños, totalmente amueblado y reformado.",
  "priceMonth": 450.0,
  "city": "Valencia",
  "zone": "Benimaclet",
  "rooms": 4,
  "bathrooms": 2,
  "expensesIncluded": true,
  "latitude": 39.4813,
  "longitude": -0.3486,
  "address": "Calle Universidad 15",
  "squareMeters": 110,
  "isFurnished": true
}
```

**Respuesta 201 Created:** Devuelve el objeto de propiedad creado con su `id` asignado.

---

### Módulo de Favoritos (`/users/me/favorites`)

| Método | Ruta | Descripción | Auth requerida |
|---|---|---|---|
| GET | `/users/me/favorites` | Listar pisos guardados | Si (STUDENT) |
| POST | `/users/me/favorites/{propertyId}` | Guardar un piso | Si (STUDENT) |
| DELETE | `/users/me/favorites/{propertyId}` | Eliminar un favorito | Si (STUDENT) |

---

### Módulo de Hogares (`/households`)

| Método | Ruta | Descripción | Auth requerida |
|---|---|---|---|
| GET | `/households` | Listar hogares del usuario autenticado | Si |
| GET | `/households/{id}` | Ver detalle de un hogar | Si (miembro) |
| POST | `/households` | Crear nuevo hogar | Si |
| PUT | `/households/{id}` | Actualizar hogar | Si (creador) |
| DELETE | `/households/{id}` | Eliminar hogar | Si (creador) |
| POST | `/households/{id}/join` | Unirse a un hogar | Si |
| DELETE | `/households/{id}/leave` | Abandonar un hogar | Si (miembro) |
| GET | `/households/{id}/members` | Ver miembros del hogar | Si (miembro) |

#### POST `/households`

**Cuerpo de la petición:**
```json
{
  "name": "Piso Valencia Estudiantes 2026",
  "propertyId": 5
}
```

**Respuesta 201 Created:**
```json
{
  "id": 3,
  "name": "Piso Valencia Estudiantes 2026",
  "createdBy": 1,
  "propertyId": 5,
  "createdAt": "2026-02-09T11:00:00"
}
```

---

### Módulo de Gastos (`/households/{householdId}/bills`)

| Método | Ruta | Descripción | Auth requerida |
|---|---|---|---|
| GET | `/households/{id}/bills` | Listar gastos del hogar | Si (miembro) |
| POST | `/households/{id}/bills` | Registrar nuevo gasto | Si (miembro) |
| PUT | `/households/{id}/bills/{billId}` | Actualizar un gasto | Si (creador) |
| DELETE | `/households/{id}/bills/{billId}` | Eliminar un gasto | Si (creador) |
| GET | `/households/{id}/bills/stats` | Estadísticas de gastos | Si (miembro) |

#### POST `/households/{id}/bills`

**Cuerpo de la petición:**
```json
{
  "type": "ELECTRICITY",
  "amountTotal": 80.00,
  "periodYear": 2026,
  "periodMonth": 2,
  "dueDate": "2026-02-28",
  "splits": [
    { "userId": 1, "amount": 40.00 },
    { "userId": 2, "amount": 40.00 }
  ]
}
```

**Respuesta 201 Created:**
```json
{
  "id": 12,
  "householdId": 3,
  "type": "ELECTRICITY",
  "amountTotal": 80.00,
  "periodYear": 2026,
  "periodMonth": 2,
  "dueDate": "2026-02-28",
  "status": "pending",
  "createdBy": 1,
  "createdAt": "2026-02-09T12:00:00",
  "splits": [
    { "billId": 12, "userId": 1, "amount": 40.00 },
    { "billId": 12, "userId": 2, "amount": 40.00 }
  ]
}
```

#### GET `/households/{id}/bills/stats`

**Respuesta 200 OK:**
```json
{
  "householdId": 3,
  "periodYear": 2026,
  "periodMonth": 2,
  "totalAmount": 530.00,
  "byType": {
    "RENT": 400.00,
    "ELECTRICITY": 80.00,
    "INTERNET": 40.00,
    "WATER": 0.00,
    "OTHER": 10.00
  },
  "pendingBills": 2,
  "paidBills": 1
}
```

---

### Módulo de Administración (`/admin`)

Accesible únicamente para usuarios con rol `ADMIN`.

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/admin/users` | Listar todos los usuarios |
| GET | `/admin/users/{id}` | Ver usuario específico |
| DELETE | `/admin/users/{id}` | Eliminar usuario |
| PUT | `/admin/users/{id}/role` | Cambiar rol de un usuario |
| GET | `/admin/properties` | Listar todas las propiedades |
| DELETE | `/admin/properties/{id}` | Eliminar cualquier propiedad |
| GET | `/admin/stats` | Estadísticas globales del sistema |

#### GET `/admin/stats`

**Respuesta 200 OK:**
```json
{
  "totalUsuarios": 150,
  "totalEstudiantes": 120,
  "totalPropietarios": 28,
  "totalAdmins": 2,
  "totalPropiedades": 45,
  "propiedadesDisponibles": 38,
  "timestamp": "2026-02-09T15:30:00"
}
```

---

## Gestión de Respuestas y Errores

La API utiliza los códigos de estado HTTP estándar y una estructura de error uniforme para facilitar el manejo en el cliente.

### Códigos de estado utilizados

| Código | Significado | Cuándo se usa |
|---|---|---|
| 200 | OK | Petición exitosa con datos en la respuesta |
| 201 | Created | Recurso creado correctamente |
| 204 | No Content | Operación éxitosa sin cuerpo de respuesta (DELETE) |
| 400 | Bad Request | Cuerpo de la petición inválido o campos faltantes |
| 401 | Unauthorized | No hay sesión activa |
| 403 | Forbidden | El usuario no tiene permisos sobre el recurso |
| 404 | Not Found | El recurso solicitado no existe |
| 409 | Conflict | El recurso ya existe (email duplicado, favorito repetido) |
| 500 | Internal Server Error | Error inesperado en el servidor |

### Estructura de respuesta de error

```json
{
  "error": "Descripcion del error",
  "code": 404
}
```

### Ejemplos de errores comunes

**401 Unauthorized — sesión no activa:**
```json
{
  "error": "Autenticacion requerida. Por favor, inicia sesion.",
  "code": 401
}
```

**403 Forbidden — rol insuficiente:**
```json
{
  "error": "No tienes permisos suficientes para acceder a este recurso",
  "requiredRoles": ["OWNER"],
  "yourRole": "STUDENT"
}
```

**404 Not Found — recurso inexistente:**
```json
{
  "error": "Propiedad con id 99 no encontrada",
  "code": 404
}
```

**409 Conflict — email ya registrado:**
```json
{
  "error": "Ya existe un usuario con ese email",
  "code": 409
}
```

---

## Seguridad y Autenticación

### Hashing de contraseñas

Las contraseñas nunca se almacenan en texto plano. Se utiliza **jBCrypt** con un factor de coste 12, que incluye un salt aleatorio en cada hash generado.

### Gestión de sesiónes con Cookie

Se utiliza autenticación basada en sesiónes mediante cookie `HttpOnly`, lo que protege contra ataques XSS ya que el valor de la cookie no es accesible desde JavaScript del lado del cliente.

**Configuración de la sesión:**
```kotlin
install(Sessions) {
    cookie<UserSession>("USER_SESSION") {
        cookie.path = "/"
        cookie.maxAgeInSeconds = 86400  // 24 horas
        cookie.httpOnly = true
    }
}
```

**Estructura interna de la sesión:**
```kotlin
@Serializable
data class UserSession(
    val id: Long,
    val email: String,
    val role: Role
)
```

### Protección de rutas por rol

Se implementan extension functions que comprueban el rol del usuario antes de ejecutar la lógica de negocio. Si la sesión no existe o el rol es insuficiente, la ruta responde inmediatamente con el código de error correspondiente.

```kotlin
// Solo continua si el usuario tiene sesion activa
val session = call.requireSession() ?: return@post

// Solo continua si el usuario es propietario
val session = call.requireOwnerRole() ?: return@post

// Solo continua si el usuario es el creador del recurso
call.requireOwnership(resourceOwnerId) ?: return@delete
```

---

## Conexión con la App Cliente

### Intercambio de datos JSON

La comúnicación entre el backend Ktor y la app Angular se realiza exclusivamente mediante JSON sobre HTTP. Angular utiliza el módulo `HttpClient` de `@angular/common/http` para realizar las peticiónes. El cliente incluye automáticamente la cabecera `Content-Type: application/json` en todas las peticiónes con cuerpo.

**Ejemplo de petición desde Angular:**
```typescript
// src/app/services/data.ts
login(body: any) {
  return this.http.post(`${this.url}/users/auth/login`, body);
}
```
```typescript
// Uso desde un componente (login.ts)
this.data.login({ email: 'user@mail.com', password: '123456' }).subscribe({
  next: (res) => console.log('Login OK:', res),
  error: (err) => console.error('Error:', err)
});
```

### Gestión de cookies desde Angular

Dado que la autenticación se basa en cookies, el cliente debe reenviar automáticamente la cookie `USER_SESSION` en cada petición posterior al login. En Angular esto se gestióna mediante el interceptor `credentialsInterceptor`, que añade `withCredentials: true` a todas las peticiónes dirigidas al backend.

```typescript
// src/app/services/credentials-interceptor.ts
const authReq = req.clone({
  withCredentials: true
});
return next(authReq);
```

Este interceptor está registrado globalmente en `app.config.ts`:
```typescript
provideHttpClient(
  withInterceptors([credentialsInterceptor])
)
```

### Requisitos de red para el despliegue

En **desarrollo local**, tanto el servidor como el dispositivo móvil deben estar conectados a la misma red Radmin VPN. La URL base de la API apunta a la IP VPN del equipo que ejecuta el contenedor Docker.

En **producción**, el backend se despliega en un servidor con IP pública y la base de datos se aloja en AWS RDS. La app Flutter apunta a la URL pública del servidor. Se recomienda configurar HTTPS mediante un proxy inverso (Nginx + Certbot) para garantizar el cifrado de la comúnicacion.

---

## Conclusiones

### Dificultades encontradas en el mapeo ORM

La principal dificultad fue el manejo de relaciones N:M con Exposed. A diferencia de ORMs como Hibernate, Exposed no gestióna estas relaciones de forma automatica, por lo que fue necesario implementar manualmente las operaciónes de inserción y borrado en las tablas intermedias (`property_tags`, `bill_splits`). También requirio atención la correcta configuración de las transacciones para garantizar la atomicidad en operaciónes que afectan a varias tablas.

### Ventajas de la arquitectura basada en servicios

La separación en capas demostro su valor desde las primeras iteraciones del desarrollo. Modificar la lógica de validacion o de calculo (por ejemplo, cambiar como se calcula el reparto de gastos) no requirio tocar los controladores ni los modelos de datos. Esto facilito también las pruebas, ya que cada capa puede probarse de forma aislada. Ktor y las corrutinas de Kotlin permitieron manejar peticiónes concurrentes de forma eficiente y con un código legible.

### Posibles mejoras futuras

Entre las mejoras identificadas destacan: implementar notificaciones push mediante Firebase Cloud Messaging para recordatorios de vencimiento de gastos, añadir un sistema de valoraciones entre propietarios e inquilinos, introducir paginación en los endpoints de listado para mejorar el rendimiento con grandes volúmenes de datos, y migrar la autenticación a JWT para facilitar la integración con plataformás de terceros.
