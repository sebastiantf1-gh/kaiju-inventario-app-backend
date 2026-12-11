# Backend de usuarios — Kaiju

API REST en Java y Spring Boot que gestiona **usuarios, roles y autenticación con JWT**. Se construyó tomando como base el código del backend desarrollado previamente por el equipo en Fullstack II (proyecto *Sonido Vivo*). Para no alterar el repositorio original de aquella asignatura, se exportó una copia limpia del código base y se inicializó en este repositorio independiente desde cero (motivo por el cual el historial de commits comienza a partir de la adaptación para **Kaiju**).

- Repositorio de la app Kaiju: **https://github.com/benjav892/kaiju-inventario-app.git**

## Integrantes

| Nombre completo |
| --- |
| Benjamin Vasquez |
| Camilo Vera |
| Sebastian Toro |

## Tecnologías

- Java 21 y Spring Boot 4.1.2 (Maven Wrapper incluido: `mvnw` / `mvnw.cmd`)
- Spring Security con JWT (jjwt 0.13.0), contraseñas con BCrypt
- Spring Data JPA (Hibernate con `ddl-auto=validate`: las tablas las crea Flyway)
- Flyway para las migraciones y **MySQL 8**
- SpringDoc / OpenAPI (Swagger UI)
- Tomcat embebido en el puerto `8080`, con prefijo de ruta `/api`

## Funcionalidades

- Registro, inicio de sesión (devuelve token JWT y datos del usuario) y consulta del usuario autenticado.
- **CRUD de usuarios** (solo rol Administrador): crear, listar, consultar, actualizar y eliminar.
- Roles cargados por migración: `Administrador`, `Vendedor`, `Cliente` y `Encargado de inventario`.
- Validación de datos de entrada y manejo centralizado de errores (`GlobalExceptionHandler`).
- Usuarios de prueba cargados al arrancar (`DataSeeder`).

## Endpoints

Todas las rutas parten de `/api`.

### Autenticación (sin token)

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/v1/auth/register` | Registrar un usuario |
| `POST` | `/api/v1/auth/login` | Iniciar sesión con `email` y `password`. Devuelve `accessToken`, `tokenType` (`Bearer`), `expiresIn` y el `usuario` con su rol |
| `GET` | `/api/v1/auth/me` | Usuario autenticado (requiere token) |

### Usuarios (requieren token de un Administrador)

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `GET` | `/api/v1/usuarios` | Listar usuarios | 200, 401, 403 |
| `GET` | `/api/v1/usuarios/{id}` | Consultar un usuario | 200, 404 |
| `POST` | `/api/v1/usuarios` | Crear un usuario asignando su rol | 201, 400, 409 (correo ya registrado) |
| `PUT` | `/api/v1/usuarios/{id}` | Modificar datos y/o rol | 200, 400, 404 |
| `DELETE` | `/api/v1/usuarios/{id}` | Eliminar un usuario | 204, 404, 409 (no puede eliminar su propia cuenta) |

Se envía el token en el encabezado `Authorization: Bearer <token>`. Sin token responde `401`; con token pero sin rol Administrador, `403`.

**Cuerpo para crear** (`POST /api/v1/usuarios`): `nombre`, `apellido`, `email`, `password`, `numeroTelefono` (opcional) y `rol` (nombre del rol, por ejemplo `"Vendedor"`).

**Reglas de validación:**
- El correo debe terminar en `@duoc.cl`, `@profesor.duoc.cl` o `@gmail.com`.
- La contraseña tiene entre 4 y 64 caracteres.
- Nombre y apellido son obligatorios (máximo 100 caracteres).

**Cuerpo para actualizar** (`PUT`): `nombre`, `apellido`, `numeroTelefono` y `rol` (opcional).

## Organización del proyecto

```
kaiju-inventario-app-backend/
├─ .mvn/
│  └─ wrapper/
│     └─ maven-wrapper.properties
├─ src/
│  ├─ main/
│  │  ├─ java/
│  │  │  └─ cl/
│  │  │     └─ duoc/
│  │  │        └─ kaijuapp_backend/
│  │  │           ├─ auth/
│  │  │           │  ├─ config/
│  │  │           │  │  ├─ DataSeeder.java
│  │  │           │  │  ├─ GlobalExceptionHandler.java
│  │  │           │  │  ├─ OpenApiConfig.java
│  │  │           │  │  └─ SecurityConfig.java
│  │  │           │  ├─ controller/
│  │  │           │  │  ├─ AuthController.java
│  │  │           │  │  └─ UsuarioController.java
│  │  │           │  ├─ dto/
│  │  │           │  │  ├─ AuthResponse.java
│  │  │           │  │  ├─ LoginRequest.java
│  │  │           │  │  ├─ RegistroRequest.java
│  │  │           │  │  ├─ UsuarioCreateRequest.java
│  │  │           │  │  ├─ UsuarioResponse.java
│  │  │           │  │  └─ UsuarioUpdateRequest.java
│  │  │           │  ├─ security/
│  │  │           │  │  ├─ JwtAuthenticationFilter.java
│  │  │           │  │  └─ JwtService.java
│  │  │           │  └─ service/
│  │  │           │     ├─ AuthService.java
│  │  │           │     └─ UsuarioService.java
│  │  │           ├─ model/
│  │  │           │  ├─ Rol.java
│  │  │           │  └─ Usuario.java
│  │  │           ├─ repository/
│  │  │           │  ├─ RolRepository.java
│  │  │           │  └─ UsuarioRepository.java
│  │  │           └─ KaijuAppBackendApplication.java
│  │  └─ resources/
│  │     ├─ db/
│  │     │  └─ migration/
│  │     │     ├─ V1__create_table_rol.sql
│  │     │     ├─ V2__create_table_usuario.sql
│  │     │     ├─ V3__insert_roles.sql
│  │     │     └─ V4__insert_rol_encargado_inventario.sql
│  │     └─ application.properties
│  └─ test/
│     └─ java/
│        └─ cl/
│           └─ duoc/
│              └─ kaijuapp_backend/
│                 └─ SonidovivoBackendApplicationTests.java
├─ target/
│  ├─ classes/
│  │  ├─ cl/
│  │  │  └─ duoc/
│  │  │     └─ kaijuapp_backend/
│  │  │        ├─ auth/
│  │  │        │  ├─ config/
│  │  │        │  │  ├─ DataSeeder.class
│  │  │        │  │  ├─ GlobalExceptionHandler.class
│  │  │        │  │  ├─ GlobalExceptionHandler$ErrorResponse.class
│  │  │        │  │  ├─ OpenApiConfig.class
│  │  │        │  │  └─ SecurityConfig.class
│  │  │        │  ├─ controller/
│  │  │        │  │  ├─ AuthController.class
│  │  │        │  │  └─ UsuarioController.class
│  │  │        │  ├─ dto/
│  │  │        │  │  ├─ AuthResponse.class
│  │  │        │  │  ├─ AuthResponse$AuthResponseBuilder.class
│  │  │        │  │  ├─ LoginRequest.class
│  │  │        │  │  ├─ RegistroRequest.class
│  │  │        │  │  ├─ UsuarioCreateRequest.class
│  │  │        │  │  ├─ UsuarioResponse.class
│  │  │        │  │  ├─ UsuarioResponse$UsuarioResponseBuilder.class
│  │  │        │  │  └─ UsuarioUpdateRequest.class
│  │  │        │  ├─ security/
│  │  │        │  │  ├─ JwtAuthenticationFilter.class
│  │  │        │  │  └─ JwtService.class
│  │  │        │  └─ service/
│  │  │        │     ├─ AuthService.class
│  │  │        │     └─ UsuarioService.class
│  │  │        ├─ model/
│  │  │        │  ├─ Rol.class
│  │  │        │  ├─ Rol$RolBuilder.class
│  │  │        │  ├─ Usuario.class
│  │  │        │  └─ Usuario$UsuarioBuilder.class
│  │  │        ├─ repository/
│  │  │        │  ├─ RolRepository.class
│  │  │        │  └─ UsuarioRepository.class
│  │  │        └─ KaijuAppBackendApplication.class
│  │  ├─ db/
│  │  │  └─ migration/
│  │  │     ├─ V1__create_table_rol.sql
│  │  │     ├─ V2__create_table_usuario.sql
│  │  │     ├─ V3__insert_roles.sql
│  │  │     └─ V4__insert_rol_encargado_inventario.sql
│  │  └─ application.properties
│  ├─ generated-sources/
│  │  └─ annotations/
│  ├─ generated-test-sources/
│  │  └─ test-annotations/
│  ├─ maven-status/
│  │  └─ maven-compiler-plugin/
│  │     ├─ compile/
│  │     │  └─ default-compile/
│  │     │     ├─ createdFiles.lst
│  │     │     └─ inputFiles.lst
│  │     └─ testCompile/
│  │        └─ default-testCompile/
│  │           ├─ createdFiles.lst
│  │           └─ inputFiles.lst
│  └─ test-classes/
│     └─ cl/
│        └─ duoc/
│           ├─ kaijuapp_backend/
│           │  └─ KaijuAppBackendApplicationTests.class
│           └─ sonidovivo_backend/
│              └─ SonidovivoBackendApplicationTests.class
├─ .env
├─ .env.example
├─ .gitattributes
├─ .gitignore
├─ compose.yaml
├─ init-db.sql
├─ mvnw
├─ mvnw.cmd
├─ pom.xml
└─ README.md

```
## Flujo de Autenticación JWT y Autorización

La API es **stateless**: no guarda sesiones en el servidor. El usuario inicia sesión una vez, recibe un token JWT (firmado con HS256, con emisor, destinatario y expiración) y lo envía en cada solicitud con `Authorization: Bearer <token>`. `JwtAuthenticationFilter` lo valida y `SecurityConfig` decide si la ruta se permite.

```mermaid
sequenceDiagram
    autonumber
    actor App as App Android (Kaiju)
    participant Sec as SecurityConfig / JwtFilter
    participant Auth as AuthController / Service
    participant UserCtrl as UsuarioController
    participant DB as MySQL (EC2)

    Note right of App: 1. Inicio de sesión (POST /api/v1/auth/login)
    App->>Auth: POST /api/v1/auth/login (email, password)
    Auth->>DB: Buscar usuario por email y rol
    DB-->>Auth: Usuario (hash BCrypt) y Rol
    Auth->>Auth: Verificar contraseña con BCrypt
    alt Credenciales inválidas
        Auth-->>App: 401 Unauthorized (Credenciales inválidas)
    else Credenciales válidas
        Auth-->>App: 200 OK (accessToken JWT, usuario, rol)
    end

    Note right of App: 2. Operación protegida (GET /api/v1/usuarios)
    App->>Sec: GET /api/v1/usuarios + Header Authorization Bearer token
    Sec->>Sec: Validar firma HS256, issuer, audience y expiración
    alt Token ausente, inválido o expirado
        Sec-->>App: 401 Unauthorized
    else Token válido sin rol Administrador
        Sec-->>App: 403 Forbidden (Permisos insuficientes)
    else Token válido con ROLE_ADMINISTRADOR
        Sec->>UserCtrl: Solicitud autorizada
        UserCtrl->>DB: SELECT * FROM usuario
        DB-->>UserCtrl: Lista de usuarios
        UserCtrl-->>App: 200 OK (Lista UsuarioResponse)
    end
```
### Ciclo de Estados de Sesión y Autenticación

```mermaid
stateDiagram-v2
    [*] --> NoAutenticado : Inicio de la app
    NoAutenticado --> Autenticando : Envía credenciales (POST /api/v1/auth/login)
    Autenticando --> NoAutenticado : 401 Unauthorized (Credenciales inválidas)
    Autenticando --> SesionActiva : 200 OK (Recibe accessToken JWT)
    SesionActiva --> PeticionAutorizada : Token válido + rol permitido (200 OK)
    SesionActiva --> AccesoDenegado : Token válido sin rol Administrador (403 Forbidden)
    SesionActiva --> NoAutenticado : Token expirado (401) o cierre de sesión
```

### Qué responde la API ante un rechazo
 
| Situación | Código | Quién lo genera |
|---|---|---|
| Login con correo o contraseña incorrectos | `401` | `AuthService` (`ResponseStatusException`) → `GlobalExceptionHandler` |
| Ruta protegida sin token, con token inválido o vencido | `401` | `HttpStatusEntryPoint` configurado en `SecurityConfig` |
| Token válido pero sin rol Administrador en `/api/v1/usuarios/**` | `403` | `SecurityConfig` (`hasRole("ADMINISTRADOR")`) |
| Datos de entrada inválidos o JSON mal formado | `400` | `GlobalExceptionHandler` |
 
Rutas públicas: `/api/v1/auth/login`, `/api/v1/auth/register`, Swagger y `/api/v3/api-docs`. Todo lo demás exige un token válido.

## Base de datos

### Roles y usuarios de demostración

MySQL, con las tablas `rol` y `usuario`, creadas por las migraciones de Flyway al arrancar el backend. Los usuarios de prueba (contraseñas guardadas con hash BCrypt) los crea `DataSeeder` si no existen:

Al arrancar, `DataSeeder` crea tres cuentas de demostración si no existen. **Sus contraseñas no se
publican en este repositorio: se definen en el archivo `.env`** (parte de `.env.example`, que solo
trae valores genéricos).

| Rol | Correo de demostración | Qué puede hacer |
| --- | --- | --- |
| Administrador | `admin@duoc.cl` | CRUD de usuarios (`/v1/usuarios`) y todo lo de los demás perfiles en la app |
| Vendedor | `vendedor@duoc.cl` | Ver catálogo y registrar salidas por venta en la app |
| Cliente | `cliente@gmail.com` | Rol inicial de `POST /v1/auth/register`; no puede gestionar usuarios |
| Encargado de inventario | (se crea desde la app; rol agregado en la migración V4) | Registrar entradas, salidas y ajustes; ver alertas en la app |

Son cuentas ficticias de demostración.

### Diagrama entidad-relación
 
```mermaid
erDiagram
    ROL ||--o{ USUARIO : "tiene"
    ROL {
        BIGINT id PK
        VARCHAR nombre_rol UK
        VARCHAR descripcion
    }
    USUARIO {
        BIGINT id_usuario PK
        VARCHAR nombre
        VARCHAR apellido
        VARCHAR password "hash BCrypt"
        VARCHAR email UK
        VARCHAR numero_telefono
        TIMESTAMP fecha_registro
        BIGINT id_rol FK
    }
```
 
Un rol puede tener muchos usuarios; cada usuario tiene exactamente un rol (`usuario.id_rol` → `rol.id`).
La contraseña nunca se guarda en texto plano: se almacena con hash BCrypt y la API jamás la devuelve.

## Variables de entorno

La configuración sale del archivo `.env` (que no se sube a GitHub; el repositorio incluye `.env.example`):

| Variable | Descripción |
|---|---|
| `DB_HOST` / `DB_PORT` | Servidor y puerto de MySQL (por defecto `localhost` y `3306`) |
| `DB_NAME` | Nombre de la base de datos (`kaijuapp`) |
| `DB_USER` / `DB_PASS` | Usuario y contraseña de MySQL |
| `JWT_SECRET` | Secreto para firmar los tokens (**mínimo 32 caracteres**) |
| `CORS_ORIGINS` | Orígenes permitidos, separados por coma |

## Cómo ejecutarlo

**Requisitos:** JDK 21 y Docker (o un MySQL 8 propio).

1. Clonar este repositorio.
2. Crear el `.env` a partir del ejemplo y completar `DB_PASS` y `JWT_SECRET`:
   ```bash
   cp .env.example .env
   ```
3. Levantar MySQL con Docker (`compose.yaml` usa `mysql:8.0` y ejecuta `init-db.sql`, que crea la base de datos):
   ```bash
   docker compose up -d
   ```
4. Ejecutar el backend desde la carpeta raíz (para que lea el `.env`):
   ```bash
   ./mvnw spring-boot:run
   ```
   En Windows: `mvnw.cmd spring-boot:run`.
5. Comprobar que responde en Swagger: `http://localhost:8080/api/swagger-ui.html`

**Probar el CRUD en Swagger:**
1. `POST /api/v1/auth/login` con `admin@duoc.cl` y su contraseña.
2. Copiar el `accessToken`, presionar **Authorize** y pegarlo.
3. Probar los endpoints de `/api/v1/usuarios`.

## Despliegue

El backend corre en una instancia **AWS EC2** (Ubuntu) asociada a una **Elastic IP** (`34.232.163.85`), por lo que mantiene una dirección fija entre reinicios de la máquina:

- **URL base de la API (consumida por la app Android):** `http://34.232.163.85:8080/api/`
- **Documentación interactiva (Swagger UI):** [http://34.232.163.85:8080/api/swagger-ui/index.html#/](http://34.232.163.85:8080/api/swagger-ui/index.html#/)

## Consumo desde la app móvil

La app (Kotlin y Jetpack Compose) consume este backend con Retrofit:
- **Inicio de sesión** contra `POST /api/v1/auth/login`; el rol que devuelve define lo que ve cada perfil.
- **Gestión de usuarios** (solo Administrador): lista, crea, edita y elimina usuarios con `/api/v1/usuarios`.
