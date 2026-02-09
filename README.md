# Flatly Backend

> Servicio backend para la gestión de pisos compartidos, gastos y convivencia entre estudiantes y propietarios.

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.21-purple?logo=kotlin)](https://kotlinlang.org/)
[![Ktor](https://img.shields.io/badge/Ktor-3.3.3-blue?logo=ktor)](https://ktor.io/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-orange?logo=mysql)](https://www.mysql.com/)
[![Docker](https://img.shields.io/badge/Docker-Compose-blue?logo=docker)](https://www.docker.com/)

---

## 📋 Tabla de Contenidos

- [Descripción del Proyecto](#-descripción-del-proyecto)
- [Equipo de Desarrollo](#-equipo-de-desarrollo)
- [Tecnologías y Stack](#-tecnologías-y-stack)
- [Arquitectura e Infraestructura](#-arquitectura-e-infraestructura)
- [Modelo de Datos](#-modelo-de-datos)
- [Configuración y Puesta en Marcha](#-configuración-y-puesta-en-marcha)
- [Documentación de la API](#-documentación-de-la-api)
- [Ejemplos de Objetos JSON](#-ejemplos-de-objetos-json)
- [Gestión de Respuestas y Errores](#-gestión-de-respuestas-y-errores)
- [Seguridad y Middleware](#-seguridad-y-middleware)
- [Roadmap](#-roadmap)

---

## 🎯 Descripción del Proyecto

**Flatly** es una aplicación diseñada para facilitar la convivencia, la búsqueda de piso y el control de gastos compartidos entre estudiantes y propietarios.

### Funcionalidades Principales

#### Para Estudiantes 🎓
- Búsqueda y gestión de pisos de forma sencilla
- Control y división de gastos del piso
- Estadísticas y recordatorios para una mejor organización
- Sistema de favoritos para propiedades

#### Para Propietarios 🏠
- Publicación de viviendas
- Gestión de inquilinos
- Creación de hogares (grupos de convivencia)
- Control de gastos compartidos

---

## 👥 Equipo de Desarrollo

- **Saúl Pérez**
- **Pablo Conejos**
- **Alejandro Bono**
- **Paula Benlloch**
- **Hugo Catalán**

---

## 🛠 Tecnologías y Stack

### Backend
- **Lenguaje:** Kotlin 2.2.21
- **Framework Web:** Ktor 3.3.3 (Server-side)
- **Base de Datos:** MySQL 8.0
- **ORM:** Exposed 0.52.0 (Kotlin SQL Framework)

### Infraestructura
- **Contenedorización:** Docker & Docker Compose
- **Red de Desarrollo:** Radmin VPN (Conectividad híbrida para pruebas remotas)
- **Hosting de BD:** AWS RDS (Producción)

### Frontend (Separado)
- **Framework:** Flutter/Dart
- **Plataformas:** Web y Móvil

### Dependencias Principales

```kotlin
// Ktor Server
implementation("io.ktor:ktor-server-core")
implementation("io.ktor:ktor-server-netty")
implementation("io.ktor:ktor-server-content-negotiation")
implementation("io.ktor:ktor-serialization-kotlinx-json")

// Exposed ORM
implementation("org.jetbrains.exposed:exposed-core:0.52.0")
implementation("org.jetbrains.exposed:exposed-jdbc:0.52.0")
implementation("org.jetbrains.exposed:exposed-java-time:0.52.0")

// Authentication & Sessions
implementation("io.ktor:ktor-server-auth")
implementation("io.ktor:ktor-server-sessions")

// Password Hashing
implementation("org.mindrot:jbcrypt:0.4")

// MySQL Driver
implementation("mysql:mysql-connector-java:8.0.29")

// Firebase Integration
implementation("io.ktor:ktor-client-core")
implementation("io.ktor:ktor-client-cio")
```

---

## 🏗 Arquitectura e Infraestructura

El sistema está completamente contenerizado para garantizar la paridad entre los entornos de desarrollo y producción.

### Entorno Docker

El despliegue se gestiona mediante dos contenedores:

1. **`api-backend`**: Ejecuta la aplicación Ktor
    - Puerto: **8080**
    - Imagen: Custom build desde Dockerfile

2. **`mysql_db`**: Instancia de MySQL
    - Puerto: **3306**
    - Volumen persistente: `mysql_data`

### Diagrama de Arquitectura

```
┌─────────────────────────────────────────────────────────┐
│                    Docker Compose                        │
├─────────────────────────────────────────────────────────┤
│                                                           │
│  ┌──────────────────┐         ┌──────────────────┐     │
│  │   api-backend    │────────▶│    mysql_db      │     │
│  │   (Ktor Server)  │         │   (MySQL 8.0)    │     │
│  │   Port: 8080     │         │   Port: 3306     │     │
│  └──────────────────┘         └──────────────────┘     │
│         │                              │                 │
│         │                              │                 │
│         └──────────────────────────────┘                 │
│              Network: app_network                        │
│                                                           │
└─────────────────────────────────────────────────────────┘
         │                              │
         ▼                              ▼
    Frontend (Flutter)          Radmin VPN Testing
```

### Conexión mediante Radmin VPN

Para las pruebas de integración con el Frontend (Flutter), se utiliza **Radmin VPN**. El contenedor del Backend es accesible mediante la IP asignada por la VPN, permitiendo que dispositivos externos en la misma red virtual consuman la API sin necesidad de configuraciones de red complejas o despliegues en la nube.

---

## 📊 Modelo de Datos

### Diagrama Entidad-Relación

El modelo de datos sigue un diseño normalizado con las siguientes entidades principales:

#### 1. **users** - Usuarios del Sistema
```sql
CREATE TABLE users (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  role ENUM('STUDENT','OWNER', 'ADMIN') NOT NULL,
  name VARCHAR(120) NOT NULL,
  email VARCHAR(180) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  phone VARCHAR(20) NULL,
  avatar_url VARCHAR(255) NULL
) ENGINE=InnoDB;
```

#### 2. **properties** - Propiedades Publicadas
```sql
CREATE TABLE properties (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  owner_id BIGINT UNSIGNED NOT NULL,
  title VARCHAR(150) NOT NULL,
  description TEXT NULL,
  price_month DECIMAL(10,2) NOT NULL,
  city VARCHAR(80) NOT NULL,
  zone VARCHAR(120) NOT NULL,
  rooms TINYINT UNSIGNED NOT NULL,
  expenses_included BOOLEAN NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  latitude DECIMAL(10,8) NULL,
  longitude DECIMAL(11,8) NULL,
  address VARCHAR(255) NULL,
  is_available BOOLEAN NOT NULL DEFAULT true,
  bathrooms INT NOT NULL DEFAULT 1,
  square_meters INT NULL,
  is_furnished BOOLEAN NOT NULL DEFAULT false,
  
  CONSTRAINT fk_properties_owner
    FOREIGN KEY (owner_id) REFERENCES users(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;
```

#### 3. **tags** y **property_tags** - Etiquetas de Propiedades
```sql
-- Etiquetas disponibles (ascensor, terraza, etc.)
CREATE TABLE tags (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(60) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- Relación N:M entre propiedades y etiquetas
CREATE TABLE property_tags (
  property_id BIGINT UNSIGNED NOT NULL,
  tag_id BIGINT UNSIGNED NOT NULL,
  PRIMARY KEY (property_id, tag_id),
  
  CONSTRAINT fk_property_tags_property
    FOREIGN KEY (property_id) REFERENCES properties(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  
  CONSTRAINT fk_property_tags_tag
    FOREIGN KEY (tag_id) REFERENCES tags(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;
```

#### 4. **favorites** - Propiedades Favoritas
```sql
CREATE TABLE favorites (
  user_id BIGINT UNSIGNED NOT NULL,
  property_id BIGINT UNSIGNED NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, property_id),
  
  CONSTRAINT fk_favorites_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  
  CONSTRAINT fk_favorites_property
    FOREIGN KEY (property_id) REFERENCES properties(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;
```

#### 5. **property_images** - Imágenes de Propiedades
```sql
CREATE TABLE property_images (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  property_id BIGINT UNSIGNED NOT NULL,
  url VARCHAR(255) NOT NULL,
  order_index INT NOT NULL DEFAULT 0,
  is_main BOOLEAN NOT NULL DEFAULT false,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  
  CONSTRAINT fk_property_images_property
    FOREIGN KEY (property_id) REFERENCES properties(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;
```

#### 6. **households** - Hogares/Grupos de Convivencia
```sql
CREATE TABLE households (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL,
  created_by BIGINT UNSIGNED NOT NULL,
  property_id BIGINT UNSIGNED NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  
  CONSTRAINT fk_households_created_by
    FOREIGN KEY (created_by) REFERENCES users(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  
  CONSTRAINT fk_households_property
    FOREIGN KEY (property_id) REFERENCES properties(id)
    ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;
```

#### 7. **household_members** - Miembros de Hogares
```sql
CREATE TABLE household_members (
  household_id BIGINT UNSIGNED NOT NULL,
  user_id BIGINT UNSIGNED NOT NULL,
  joined_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (household_id, user_id),
  
  CONSTRAINT fk_household_members_household
    FOREIGN KEY (household_id) REFERENCES households(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  
  CONSTRAINT fk_household_members_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;
```

#### 8. **bills** - Facturas/Gastos
```sql
CREATE TABLE bills (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  household_id BIGINT UNSIGNED NOT NULL,
  type ENUM('RENT','ELECTRICITY','WATER','INTERNET','OTHER') NOT NULL,
  amount_total DECIMAL(10,2) NOT NULL,
  period_year SMALLINT UNSIGNED NOT NULL,
  period_month TINYINT UNSIGNED NOT NULL,
  due_date DATE NULL,
  created_by BIGINT UNSIGNED NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  status ENUM('pending','paid','overdue') NOT NULL DEFAULT 'pending',
  
  CONSTRAINT chk_bills_period_month CHECK (period_month BETWEEN 1 AND 12),
  CONSTRAINT fk_bills_household
    FOREIGN KEY (household_id) REFERENCES households(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_bills_created_by
    FOREIGN KEY (created_by) REFERENCES users(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;
```

#### 9. **bill_splits** - Reparto de Gastos
```sql
CREATE TABLE bill_splits (
  bill_id BIGINT UNSIGNED NOT NULL,
  user_id BIGINT UNSIGNED NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (bill_id, user_id),
  
  CONSTRAINT fk_bill_splits_bill
    FOREIGN KEY (bill_id) REFERENCES bills(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  
  CONSTRAINT fk_bill_splits_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;
```

### Relaciones Clave

- **Usuario (PROPIETARIO)** 1:N **Propiedad**
- **Propiedad** N:M **Etiqueta** (mediante property_tags)
- **Usuario** N:M **Propiedad** (favoritos)
- **Hogar** N:M **Usuario** (mediante household_members)
- **Hogar** 1:N **Factura**
- **Factura** N:M **Usuario** (mediante bill_splits)
- **Propiedad** 1:0..1 **Hogar**

---

## ⚙️ Configuración y Puesta en Marcha

### Prerequisitos

- Docker & Docker Compose instalados
- Git
- Puerto 8080 y 3306 disponibles

### Instalación

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/pca100/Flatly-Backend.git
   cd Flatly-Backend
   ```

2. **Configurar variables de entorno:**

   Crear un archivo `.env` en la raíz del proyecto:
   ```env
   DB_HOST=mysql_db
   DB_PORT=3306
   DB_NAME=app_pisos_gastos
   DB_USER=root
   DB_PASSWORD=${DB_PASSWORD}
   ```

3. **Inicializar la base de datos:**

   El script `init.sql` se ejecutará automáticamente al levantar el contenedor de MySQL por primera vez.

4. **Construir y desplegar con Docker:**
   ```bash
   docker-compose up --build -d
   ```

5. **Verificar que los servicios están corriendo:**
   ```bash
   docker-compose ps
   ```

   Deberías ver:
   ```
   NAME                IMAGE               STATUS
   api-backend         flatly-backend      Up
   mysql_db            mysql:8.0           Up
   ```

6. **Verificar logs del backend:**
   ```bash
   docker-compose logs -f api-backend
   ```

   Deberías ver:
   ```
   ✅ Conexión establecida con éxito en mysql_db
   ✅ Base de datos respondiendo correctamente
   Application started in 0.303 seconds.
   Responding at http://0.0.0.0:8080
   ```

### Scripts de Utilidad

#### Windows (`actualizar.bat`)
```batch
@echo off
echo [1/3] Actualizando desde GitHub...
git pull origin master

echo [2/3] Limpiando Docker...
docker-compose down

echo [3/3] Compilando y levantando...
docker-compose up -d --build

if %ERRORLEVEL% NEQ 0 (
    echo ❌ ERROR: La compilación ha fallado.
) else (
    echo ✅ Servidor listo en http://localhost:8080
)
pause
```

#### Linux/Mac (`deploy.sh`)
```bash
#!/bin/bash
git pull origin main
docker-compose up -d --build
```

---

## 📡 Documentación de la API

Todas las rutas requieren una sesión activa mediante Cookie (`USER_SESSION`) a menos que se indique lo contrario.

### 🔐 Autenticación y Registro (`/users/auth`)

| Método | Ruta | Body (JSON) | Descripción |
|--------|------|-------------|-------------|
| POST | `/users/auth/register` | `{"email", "password", "name"}` | Registro de nuevo usuario tradicional |
| POST | `/users/auth/login` | `{"email", "password"}` | Login tradicional con contraseña |
| POST | `/users/auth/firebase` | `{"idToken": "<TOKEN>"}` | Login social (Google/Apple) mediante Firebase |
| GET | `/users/auth/session` | — | Verifica si existe una sesión activa |
| GET | `/users/auth/logout` | — | Cierra sesión y elimina la Cookie |

#### Ejemplo: Registro
```bash
curl -X POST http://localhost:8080/users/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "estudiante@ejemplo.com",
    "password": "********",
    "name": "Juan Pérez"
  }'
```

**Respuesta exitosa (201 Created):**
```json
{
  "message": "Usuario registrado exitosamente",
  "user": {
    "id": 1,
    "role": "STUDENT",
    "name": "Juan Pérez",
    "email": "estudiante@ejemplo.com",
    "password_hash": "***HIDDEN***",
    "created_at": "2026-02-09T10:30:00",
    "phone": null,
    "avatarUrl": null
  }
}
```

---

### 👤 Perfil de Usuario (`/users/me`)

| Método | Ruta | Body (JSON) | Descripción |
|--------|------|-------------|-------------|
| GET | `/users/me` | — | Ver datos del perfil propio |
| PUT | `/users/me` | `{"name", "phone", "avatarUrl"}` | Editar datos personales |
| DELETE | `/users/me` | — | Eliminación permanente de cuenta |
| GET | `/users/me/favorites` | — | Ver lista de propiedades favoritas |
| POST | `/users/me/favorites/{propertyId}` | — | Añadir propiedad a favoritos |
| DELETE | `/users/me/favorites/{propertyId}` | — | Quitar de favoritos |

#### Ejemplo: Actualizar Perfil
```bash
curl -X PUT http://localhost:8080/users/me \
  -H "Content-Type: application/json" \
  -b "USER_SESSION=..." \
  -d '{
    "name": "Juan Pérez García",
    "phone": "+34612345678",
    "avatarUrl": "https://example.com/avatar.jpg"
  }'
```

---

### 🎓 Módulo de Estudiantes (`/students`)

| Método | Ruta | Body (JSON) | Descripción |
|--------|------|-------------|-------------|
| POST | `/students/households/join` | `{"householdId": 10}` | Unirse a un grupo/hogar |
| GET | `/students/households` | — | Ver hogares a los que pertenezco |
| GET | `/students/households/{id}` | — | Ver detalles de un hogar específico |
| DELETE | `/students/households/{id}/leave` | — | Abandonar el hogar |
| POST | `/students/bills/pay` | `{"billId", "amount"}` | Registrar pago de factura |
| GET | `/students/bills` | — | Ver facturas pendientes de pago |
| GET | `/students/bills/{id}` | — | Ver detalles de una factura |
| GET | `/students/expenses/summary` | — | Resumen de gastos personales |
| GET | `/students/expenses/history` | Query: `year`, `month` | Historial filtrado por fecha |

#### Ejemplo: Unirse a un Hogar
```bash
curl -X POST http://localhost:8080/students/households/join \
  -H "Content-Type: application/json" \
  -b "USER_SESSION=..." \
  -d '{
    "householdId": 5
  }'
```

**Respuesta exitosa (201 Created):**
```json
{
  "message": "Te has unido al hogar exitosamente",
  "householdId": 5,
  "householdName": "Piso Valencia Estudiantes 2026"
}
```

---

### 🏠 Módulo de Propietarios (`/owners`)

| Método | Ruta | Body (JSON) | Descripción |
|--------|------|-------------|-------------|
| POST | `/owners/properties` | Objeto Propiedad completo | Publicar nueva propiedad |
| GET | `/owners/properties` | — | Ver mis propiedades publicadas |
| PUT | `/owners/properties/{id}` | Objeto Propiedad | Actualizar información de propiedad |
| DELETE | `/owners/properties/{id}` | — | Eliminar anuncio de propiedad |
| POST | `/owners/households` | `{"name", "propertyId"}` | Crear un nuevo hogar |
| POST | `/owners/households/{id}/accept-tenant` | `{"userId"}` | Aceptar inquilino en el hogar |
| DELETE | `/owners/households/{householdId}/tenants/{userId}` | — | Remover inquilino del hogar |
| GET | `/owners/households/{id}/tenants` | — | Ver inquilinos del hogar |

#### Ejemplo: Publicar Propiedad
```bash
curl -X POST http://localhost:8080/owners/properties \
  -H "Content-Type: application/json" \
  -b "USER_SESSION=..." \
  -d '{
    "title": "Ático luminoso cerca de la Universidad",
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
  }'
```

---

### 👨‍💼 Módulo de Administración (`/admin`)

| Método | Ruta | Body (JSON) | Descripción |
|--------|------|-------------|-------------|
| GET | `/admin/users` | — | Lista global de usuarios |
| GET | `/admin/users/{id}` | — | Ver usuario específico |
| DELETE | `/admin/users/{id}` | — | Expulsar o borrar usuario |
| PUT | `/admin/users/{id}/role` | `{"newRole": "OWNER"}` | Cambiar rol de usuario |
| GET | `/admin/properties` | — | Ver todas las propiedades del sistema |
| DELETE | `/admin/properties/{id}` | — | Eliminar cualquier propiedad |
| PUT | `/admin/properties/transfer` | `{"propertyId", "newOwnerId"}` | Transferir propiedad a otro usuario |
| GET | `/admin/stats` | — | Estadísticas globales del sistema |

#### Ejemplo: Estadísticas del Sistema
```bash
curl -X GET http://localhost:8080/admin/stats \
  -b "USER_SESSION=..." \
  -H "Content-Type: application/json"
```

**Respuesta:**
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

## 📦 Ejemplos de Objetos JSON

### Registro de Usuario
```json
{
  "email": "ejemplo@estudiante.com",
  "password": "********",
  "name": "Juan Pérez"
}
```

### Publicación de Propiedad (Propietarios)
```json
{
  "title": "Ático luminoso cerca de la Universidad",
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

### Creación de Hogar / Grupo de Convivencia
```json
{
  "name": "Piso Valencia Estudiantes 2026",
  "propertyId": 123
}
```

### Historial de Gastos (Respuesta del servidor)
```json
[
  {
    "id": 50,
    "household_id": 5,
    "type": "INTERNET",
    "amount_total": 40.0,
    "period_year": 2026,
    "period_month": 2,
    "due_date": "2026-02-28",
    "created_by": 10,
    "created_at": "2026-02-09T10:00:00Z",
    "status": "pending",
    "splits": [
      {
        "billId": 50,
        "userId": 15,
        "amount": 20.0
      },
      {
        "billId": 50,
        "userId": 16,
        "amount": 20.0
      }
    ]
  }
]
```

---

## ⚠️ Gestión de Respuestas y Errores

La API sigue una estructura estandarizada para facilitar el manejo de excepciones en el Frontend.

### Códigos de Estado HTTP

| Código | Significado | Descripción |
|--------|-------------|-------------|
| **200** | OK | Petición exitosa con retorno de datos |
| **201** | Created | Recurso creado con éxito |
| **400** | Bad Request | Error en el formato del JSON o datos inválidos |
| **401** | Unauthorized | Sesión expirada o falta de credenciales |
| **403** | Forbidden | El usuario no tiene el rol necesario |
| **404** | Not Found | El recurso solicitado no existe |
| **500** | Internal Server Error | Error crítico del servidor o conexión con MySQL |

### Formato de Error JSON

```json
{
  "error": "No tienes permisos de PROPIETARIO para realizar esta acción"
}
```

Ejemplo de error 403:
```json
{
  "error": "No tienes permisos suficientes para acceder a este recurso",
  "required_roles": ["OWNER"],
  "your_role": "STUDENT"
}
```

---

## 🎯 Funcionalidades Clave y Decisiones de Diseño

### 🔐 Sistema de Autenticación Dual

El backend implementa **dos sistemas de autenticación** que pueden coexistir:

#### 1. Autenticación Tradicional (Email + Contraseña)
```kotlin
// Registro tradicional
POST /users/auth/register
{
  "email": "usuario@ejemplo.com",
  "password": "********",
  "name": "Juan Pérez"
}

// Login tradicional
POST /users/auth/login
{
  "email": "usuario@ejemplo.com",
  "password": "********"
}
```

#### 2. Autenticación con Firebase (Login Social)
```kotlin
// Login con Google/Apple/Facebook
POST /users/auth/firebase
{
  "idToken": "<TOKEN>" // Token de Firebase
}
```

**¿Por qué esta decisión?**
- Ofrecer **flexibilidad** a los usuarios: pueden registrarse con email tradicional o usar sus cuentas sociales
- Los usuarios de Firebase **no tienen contraseña local** (campo `password_hash` vacío)
- El sistema detecta automáticamente qué tipo de autenticación usar

**Implementación:**
```kotlin
// En UsuariosService.kt
fun login(req: LoginRequest): UsuariosDTO? {
    val user = UsuariosDAO.seleccionarPorEmail(req.email) ?: return null

    // Si el usuario viene de Firebase, no puede hacer login tradicional
    if (user.password_hash.isEmpty()) {
        println("⚠️ Firebase user attempting traditional login: ${user.email}")
        return null
    }

    return if (PasswordManager.verify(req.password, user.password_hash)) 
        user 
    else 
        null
}
```

---

### 🔒 Seguridad de Contraseñas con BCrypt

**¿Por qué BCrypt?**
- **Nunca** se almacenan contraseñas en texto plano
- BCrypt usa **salt automático** para prevenir ataques de rainbow tables
- **Resistente a fuerza bruta** gracias a su lentitud intencional

**Implementación:**
```kotlin
// En PasswordManager.kt
object PasswordManager {
    fun hash(password: String): String = 
        BCrypt.hashpw(password, BCrypt.gensalt())

    fun verify(password: String, hashed: String): Boolean = 
        BCrypt.checkpw(password, hashed)
}
```

**Flujo de registro:**
```
Usuario envía → "password123"
     ↓
BCrypt hashea → "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy"
     ↓
Se guarda en BD → password_hash (irreversible)
```

**Ejemplo de uso:**
```kotlin
// Al registrar
val nuevoUser = UsuariosDTO(
    email = req.email,
    password_hash = if (req.password.isNotEmpty()) {
        PasswordManager.hash(req.password) // ← Aquí se hashea
    } else {
        "" // Para usuarios de Firebase
    },
    // ... otros campos
)
```

---

### 🚫 Ocultación de Contraseñas en Respuestas

**Problema:** Nunca se deben devolver contraseñas hasheadas al cliente, ni siquiera en formato cifrado.

**Solución:** Todas las respuestas que devuelven usuarios **ocultan automáticamente** el campo `password_hash`.

**Implementación:**
```kotlin
// En UsuarioRoutes.kt - Ejemplo GET /users
get {
    val list = service.listarUsuarios()
    call.respond(
        list.map { it.copy(password_hash = "***HIDDEN***") } // ← Ocultación
    )
}

// Otro ejemplo - GET /users/me
get("/me") {
    val usuario = service.buscarPorId(userId)
    if (usuario != null) {
        call.respond(usuario.copy(password_hash = "***HIDDEN***")) // ← Ocultación
    }
}
```

**Resultado:**
```json
{
  "id": 1,
  "role": "STUDENT",
  "name": "Juan Pérez",
  "email": "usuario@ejemplo.com",
  "password_hash": "***HIDDEN***", // ← Nunca el hash real
  "created_at": "2026-02-09T10:30:00"
}
```

---

### 🎭 Sistema de Roles y Autorización (RBAC)

**Roles disponibles:**
```kotlin
enum class Role {
    STUDENT,   // Estudiantes que buscan piso
    OWNER,     // Propietarios que publican pisos
    ADMIN      // Administradores del sistema
}
```

**Control de Acceso por Ruta:**

| Rol | Rutas Permitidas |
|-----|------------------|
| **STUDENT** | `/students/*`, `/users/me` |
| **OWNER** | `/owners/*`, `/users/me` |
| **ADMIN** | `/admin/*`, todas las demás |

**Implementación con Extensions:**
```kotlin
// En Authorization.kt
suspend fun ApplicationCall.requireStudentRole(): UserSession? {
    return requireRole(Role.STUDENT)
}

suspend fun ApplicationCall.requireOwnerRole(): UserSession? {
    return requireRole(Role.OWNER)
}

suspend fun ApplicationCall.requireAdminRole(): UserSession? {
    return requireRole(Role.ADMIN)
}

// Uso en rutas
route("/students") {
    post("/households/join") {
        val session = call.requireStudentRole() ?: return@post
        // Solo continúa si el usuario es STUDENT
    }
}
```

**Respuesta de error si no tiene permisos:**
```json
{
  "error": "No tienes permisos suficientes para acceder a este recurso",
  "required_roles": ["OWNER"],
  "your_role": "STUDENT"
}
```

---

### 🍪 Gestión de Sesiones con Cookies

**¿Por qué Cookies en lugar de JWT?**
- **Más seguro** contra XSS (la cookie es HttpOnly)
- **Más simple** de implementar en Ktor
- **Automático** - el navegador las envía automáticamente

**Configuración:**
```kotlin
// En Security.kt
install(Sessions) {
    cookie<UserSession>("USER_SESSION") {
        cookie.path = "/"
        cookie.maxAgeInSeconds = 86400  // 24 horas
    }
}
```

**Estructura de la Sesión:**
```kotlin
@Serializable
data class UserSession(
    val email: String,
    val id: Long? = null,
    val role: Role
)
```

**Flujo de autenticación:**
```
1. Usuario hace login → POST /users/auth/login
2. Backend valida credenciales
3. Backend crea sesión → call.sessions.set(UserSession(...))
4. Cookie se envía automáticamente → Set-Cookie: USER_SESSION=...
5. Todas las peticiones futuras incluyen la cookie automáticamente
```

---

### 🔍 Extensions Helpers para Simplificar Código

Para evitar repetir código, se crearon **extensions** útiles:

```kotlin
// En SessionExtensions.kt

// Obtener ID del usuario actual o responder con error
suspend fun ApplicationCall.requireUserId(): Long? {
    val session = requireSession() ?: return null
    val userId = session.id

    if (userId == null) {
        respond(HttpStatusCode.InternalServerError, 
                mapOf("error" to "Error en la sesión: ID no disponible"))
        return null
    }

    return userId
}

// Verificar que el usuario es propietario de un recurso
suspend fun ApplicationCall.requireOwnership(resourceOwnerId: Long): Boolean {
    val userId = requireUserId() ?: return false

    if (userId != resourceOwnerId) {
        respond(HttpStatusCode.Forbidden,
                mapOf("error" to "No tienes permisos para acceder a este recurso"))
        return false
    }

    return true
}
```

**Uso en rutas:**
```kotlin
// ANTES (sin extensions):
post("/me/favorites/{propertyId}") {
    val session = call.sessions.get<UserSession>()
    if (session == null) {
        call.respond(HttpStatusCode.Unauthorized, ...)
        return@post
    }
    val userId = session.id
    if (userId == null) {
        call.respond(HttpStatusCode.InternalServerError, ...)
        return@post
    }
    // ... lógica
}

// DESPUÉS (con extensions):
post("/me/favorites/{propertyId}") {
    val userId = call.requireUserId() ?: return@post
    // ... lógica directamente
}
```

**Beneficio:** Código **más limpio, más legible** y sin repeticiones.

---

### 📅 Serialización Personalizada de Fechas

**Problema:** Java `LocalDateTime` no es serializable por defecto con kotlinx.serialization

**Solución:** Serializadores personalizados

```kotlin
// En LocalDateTimeSerializer.kt
object LocalDateTimeSerializer : KSerializer<LocalDateTime> {
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    override val descriptor = 
        PrimitiveSerialDescriptor("LocalDateTime", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: LocalDateTime) {
        encoder.encodeString(value.format(formatter))
    }

    override fun deserialize(decoder: Decoder): LocalDateTime {
        return LocalDateTime.parse(decoder.decodeString(), formatter)
    }
}
```

**Uso en DTOs:**
```kotlin
@Serializable
data class UsuariosDTO(
    val id: Long?,
    val name: String,
    @Serializable(with = LocalDateTimeSerializer::class) // ← Aquí se usa
    val created_at: LocalDateTime
)
```

**Resultado en JSON:**
```json
{
  "id": 1,
  "name": "Juan Pérez",
  "created_at": "2026-02-09T10:30:00" // ← Formato ISO estándar
}
```

---

### 🗄️ Arquitectura en Capas (Clean Architecture)

El proyecto sigue una **separación clara de responsabilidades**:

```
┌─────────────────────────────────────────────────────┐
│                    ROUTES LAYER                      │
│  (UsuarioRoutes, OwnerRoutes, StudentRoutes...)     │
│  → Maneja HTTP: recibe requests, envía responses    │
└──────────────────┬──────────────────────────────────┘
                   ↓
┌─────────────────────────────────────────────────────┐
│                   SERVICE LAYER                      │
│  (UsuariosService, PropiedadesService...)           │
│  → Lógica de negocio: validaciones, reglas         │
└──────────────────┬──────────────────────────────────┘
                   ↓
┌─────────────────────────────────────────────────────┐
│                     DAO LAYER                        │
│  (UsuariosDAO, PropiedadesDAO...)                   │
│  → Acceso a datos: queries SQL con Exposed         │
└──────────────────┬──────────────────────────────────┘
                   ↓
┌─────────────────────────────────────────────────────┐
│                   DATABASE LAYER                     │
│  (MySQL con Exposed ORM)                            │
└─────────────────────────────────────────────────────┘
```

**Ejemplo completo:**

```kotlin
// 1. ROUTE LAYER - UsuarioRoutes.kt
post("/auth/register") {
    val registerReq = call.receive<RegisterRequest>()
    val nuevoUsuario = service.register(registerReq) // ← Llama al Service
    
    if (nuevoUsuario != null) {
        call.respond(HttpStatusCode.Created, nuevoUsuario)
    } else {
        call.respond(HttpStatusCode.Conflict, ...)
    }
}

// 2. SERVICE LAYER - UsuariosService.kt
fun register(req: RegisterRequest): UsuariosDTO? {
    // Validación de negocio
    if (UsuariosDAO.seleccionarPorEmail(req.email) != null) return null
    
    val nuevoUser = UsuariosDTO(
        email = req.email,
        password_hash = PasswordManager.hash(req.password),
        // ...
    )
    
    val id = UsuariosDAO.insertar(nuevoUser) // ← Llama al DAO
    return nuevoUser.copy(id = id)
}

// 3. DAO LAYER - UsuariosDAO.kt
fun insertar(u: UsuariosDTO): Long = transaction {
    Usuarios.insert {
        it[nombre] = u.name
        it[email] = u.email
        it[password] = u.password_hash
        // ...
    } get Usuarios.id
}
```

**Ventajas:**
- **Testeable:** Cada capa se puede probar independientemente
- **Mantenible:** Cambios en una capa no afectan a las demás
- **Escalable:** Fácil añadir nuevas funcionalidades

---

### 🔄 Variables de Entorno para Múltiples Entornos

**Problema:** La configuración debe cambiar entre desarrollo local y producción (Docker).

**Solución:** Soporte dual de `.env` y variables de sistema

```kotlin
// En ConexionDB.kt
val dotenv = dotenv {
    ignoreIfMissing = true // No falla si .env no existe (Docker)
}

object ConexionDB {
    // Prioridad: System.getenv() > dotenv > default
    private val HOST = dotenv["DB_HOST"] 
                    ?: System.getenv("DB_HOST") 
                    ?: "localhost"
    
    private val USER = System.getenv("DB_USER") ?: "dam"
    private val PASSWORD = System.getenv("DB_PASSWORD") ?: error("DB_PASSWORD no configurada")
}
```

**Cómo funciona:**
```
DESARROLLO LOCAL:
  Lee .env → DB_HOST=10.8.0.1

PRODUCCIÓN (Docker):
  Lee docker-compose.yml → DB_HOST=mysql_db
  
TESTS:
  Usa valores default → DB_HOST=localhost
```

---

### 🐳 Inicialización Automática de Base de Datos

**El problema de los contenedores nuevos:**
Cuando Docker levanta MySQL por primera vez, la base de datos está vacía.

**Solución implementada:**

1. **Script SQL automático:**
```yaml
# docker-compose.yml
services:
  mysql_db:
    volumes:
      - ./init.sql:/docker-entrypoint-initdb.d/init.sql # ← Se ejecuta automáticamente
```

2. **Verificación de esquemas en Kotlin:**
```kotlin
// En ConexionDB.kt
fun conectar() {
    db = Database.connect(...)
    
    transaction(db) {
        // Crea tablas si no existen
        SchemaUtils.create(
            Usuarios,
            Propiedades,
            Tags,
            Hogares,
            Facturas
        )
        
        // Crea tablas de relación
        SchemaUtils.create(
            TagsDePropiedad,
            Favoritos,
            HouseholdMembers,
            BillSplits
        )
        
        SchemaUtils.create(PropertyImages)
        
        println("✅ Esquemas verificados/creados correctamente.")
    }
}
```

**Resultado:**
```
Primera ejecución:
  → init.sql crea la BD
  → SchemaUtils crea tablas si no existen
  → ✅ Todo listo

Ejecuciones posteriores:
  → Las tablas ya existen
  → SchemaUtils no hace nada
  → ✅ Sin errores
```

---

### 🚀 Scripts de Despliegue Automatizados

**Para Windows (`actualizar.bat`):**
```batch
@echo off
echo [1/3] Actualizando desde GitHub...
git pull origin master

echo [2/3] Limpiando Docker...
docker-compose down

echo [3/3] Compilando y levantando...
docker-compose up -d --build

if %ERRORLEVEL% NEQ 0 (
    echo ❌ ERROR: La compilación ha fallado.
) else (
    echo ✅ Servidor listo en http://localhost:8080
)
pause
```

**Para Linux/Mac (`deploy.sh`):**
```bash
#!/bin/bash
git pull origin main
docker-compose up -d --build
```

**Beneficio:** Un solo comando para actualizar todo el sistema.

---

### 📊 Logging y Debugging Mejorado

**Logs informativos en operaciones críticas:**

```kotlin
// En UsuarioRoutes.kt
post("/auth/firebase") {
    println("🔥 Recibiendo solicitud de autenticación con Firebase...")
    
    val verification = FirebaseAuthService.verifyIdToken(request.idToken)
    
    if (usuario == null) {
        println("➕ Creando nuevo usuario desde Firebase: ${firebaseUser.email}")
    } else {
        println("✅ Usuario existente de Firebase: ${firebaseUser.email}")
    }
    
    println("✅ Sesión creada para usuario de Firebase: ${usuario.email}")
}

// En ConexionDB.kt
fun conectar() {
    println("✅ Conexión establecida con éxito en $HOST")
    println("✅ Base de datos respondiendo correctamente")
}
```

**Salida de ejemplo:**
```
✅ Conexión establecida con éxito en mysql_db
✅ Base de datos respondiendo correctamente
✅ Esquemas verificados/creados correctamente.
Application started in 0.303 seconds.
Responding at http://0.0.0.0:8080
🔥 Recibiendo solicitud de autenticación con Firebase...
➕ Creando nuevo usuario desde Firebase: usuario@gmail.com
✅ Sesión creada para usuario de Firebase: usuario@gmail.com
```

---

### 🔗 Relaciones en Base de Datos con CASCADE

**Decisión de diseño:** Usar `ON DELETE CASCADE` para mantener integridad referencial.

**Ejemplo:**
```sql
-- Si se elimina un hogar, se borran automáticamente sus miembros
CREATE TABLE household_members (
  household_id BIGINT UNSIGNED NOT NULL,
  user_id BIGINT UNSIGNED NOT NULL,
  
  CONSTRAINT fk_household_members_household
    FOREIGN KEY (household_id) REFERENCES households(id)
    ON DELETE CASCADE -- ← Aquí
)
```

**Casos de uso:**

| Tabla Padre | Tabla Hija | Acción | Resultado |
|-------------|------------|--------|-----------|
| `properties` | `property_images` | DELETE CASCADE | Si borras un piso, se borran sus fotos |
| `bills` | `bill_splits` | DELETE CASCADE | Si borras una factura, se borra su reparto |
| `households` | `household_members` | DELETE CASCADE | Si borras un hogar, se borran sus miembros |
| `users` | `properties` | DELETE RESTRICT | **NO** puedes borrar un usuario si tiene pisos publicados |

---

## 🔒 Seguridad y Middleware

### Validación de Sesión

El servidor utiliza el **plugin de sesiones de Ktor** para gestionar la cookie `USER_SESSION` con información cifrada del usuario.

**Configuración de Sesión:**
```kotlin
install(Sessions) {
    cookie<UserSession>("USER_SESSION") {
        cookie.path = "/"
        cookie.maxAgeInSeconds = 86400  // 24 horas
    }
}
```

### Control de Acceso por Roles (RBAC)

Un interceptor valida el prefijo de la ruta. Si un usuario `STUDENT` intenta acceder a rutas `/owners` o `/admin`, la petición se bloquea antes de llegar a la lógica de negocio.

**Ejemplo de Extensión de Autorización:**
```kotlin
suspend fun ApplicationCall.requireOwnerRole(): UserSession? {
    val session = sessions.get<UserSession>()

    if (session == null || session.role != Role.OWNER) {
        respond(
            HttpStatusCode.Forbidden,
            mapOf("error" to "No tienes permisos de PROPIETARIO")
        )
        return null
    }

    return session
}
```

### Hashing de Contraseñas

Las contraseñas se hashean utilizando **BCrypt** antes de ser almacenadas:

```kotlin
object PasswordManager {
    fun hash(password: String): String =
        BCrypt.hashpw(password, BCrypt.gensalt())

    fun verify(password: String, hashed: String): Boolean =
        BCrypt.checkpw(password, hashed)
}
```

### Autenticación con Firebase

El backend soporta autenticación mediante **Firebase Authentication** para login social (Google, Apple, etc.):

```kotlin
suspend fun verifyIdToken(idToken: String): FirebaseTokenVerificationResponse {
    val response = client.post("${FirebaseConfig.FIREBASE_AUTH_URL}/accounts:lookup") {
        parameter("key", FirebaseConfig.FIREBASE_API_KEY)
        contentType(ContentType.Application.Json)
        setBody(mapOf("idToken" to idToken))
    }

    // Procesamiento de respuesta...
}
```

---

## 🚀 Roadmap

### En Desarrollo
- [ ] Finalizar módulo de gastos y facturación
- [ ] Sistema de notificaciones push
- [ ] Búsqueda avanzada de propiedades con filtros

### Planificado
- [ ] **Módulo de WebSockets**: Mensajería instantánea y notificaciones en tiempo real
- [ ] **Integración con Amazon S3**: Migración del almacenamiento de imágenes a buckets S3
- [ ] **Algoritmo de Liquidación Automática**: Cálculo automático de balances mensuales entre usuarios
- [ ] **Sistema de Reviews**: Valoraciones de propietarios e inquilinos
- [ ] **Panel de Analytics**: Dashboard con métricas y estadísticas detalladas
- [ ] **API de Pagos**: Integración con Stripe/PayPal para pagos online
- [ ] **Modo Offline**: Sincronización de datos cuando no hay conexión

---

## 📝 Licencia

Este proyecto es parte de un trabajo académico desarrollado para la asignatura de Acceso a Datos.

---

## 📞 Contacto y Soporte

Para reportar bugs o solicitar nuevas funcionalidades, por favor abre un issue en el repositorio de GitHub.

---

**Desarrollado con ❤️ por el equipo Flatly**