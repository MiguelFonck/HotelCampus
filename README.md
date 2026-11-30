# Hotel Campus

Aplicación para gestionar las reservas de un hotel, hecha con Spring Boot. Incluye una API REST, seguridad con JWT y una página web sencilla.

## Tecnologías
- Java 21
- Spring Boot 4.1.2 (Web, Data JPA, Validation, Security)
- PostgreSQL
- Gradle
- Lombok
- Swagger (springdoc)
- HTML, CSS y JavaScript

## Funcionalidades
- Registro e inicio de sesión
- Roles `CLIENTE` y `ADMIN`
- Gestión de tipos de habitación, habitaciones, empleados y clientes
- Reservas con una o varias habitaciones
- 10 % de descuento para clientes VIP
- No permite reservar una habitación ocupada en las mismas fechas

## Estructura
| Paquete | Contenido |
|---|---|
| `entity` | Clases que representan las tablas |
| `repository` | Acceso a la base de datos |
| `service` | Reglas del negocio |
| `dto` | Datos que entran y salen |
| `controller` | Rutas de la API |
| `config` | Seguridad, Swagger y datos iniciales |
| `exceptions` | Manejo de errores |

El front está en `src/main/resources/static/index.html`.

## Modelo de datos
- Un `TipoHabitacion` tiene muchas `Habitacion`.
- Un `Cliente` puede tener muchas `Reserva`.
- Un `Empleado` puede atender muchas `Reserva`.
- Una `Reserva` tiene uno o varios `DetalleReserva`, uno por habitación.
- `Usuario` guarda las cuentas para iniciar sesión.

## Cómo ejecutarlo

### 1. Requisitos
JDK 21 y PostgreSQL en el puerto `5433` (por ejemplo, con Docker).

### 2. Crear la base de datos
```sql
CREATE DATABASE hotel_v2;
```

### 3. Configurar las variables
Copia `.env.example` como `.env` en la raíz del proyecto y completa los valores:

```properties
DB_URL=jdbc:postgresql://localhost:5433/hotel_v2
DB_USER=tu_usuario
DB_PASSWORD=tu_contraseña
JWT_SECRET_BASE64=clave_en_base64_de_32_bytes
TIME_EXPIRATION=3600
```

Para generar la clave en PowerShell:
```powershell
$b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

El archivo `.env` no se debe compartir.

### 4. Iniciar
```powershell
.\gradlew.bat bootRun
```
También puedes ejecutar `HotelcampusApplication` desde IntelliJ.

- Página web: http://localhost:8081
- Documentación de la API: http://localhost:8081/swagger-ui.html

### 5. Crear el administrador
Regístrate desde la página (contraseña de 12 caracteres como mínimo) y ejecuta en la base de datos, con tu correo:

```sql
UPDATE usuarios SET rol = 'ADMIN' WHERE email = 'admin@hotel.com';
```
Después vuelve a iniciar sesión.

## Rutas de la API
Todas, excepto registro y login, requieren el encabezado `Authorization: Bearer <token>`.

| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/auth/registro` | Público |
| POST | `/api/auth/login` | Público |
| GET | `/api/tipos`, `/api/habitaciones`, `/api/empleados` (y `/{id}`) | CLIENTE, ADMIN |
| GET | `/api/habitaciones/tipo/{tipoId}` | CLIENTE, ADMIN |
| POST | `/api/tipos`, `/api/habitaciones`, `/api/empleados` | ADMIN |
| GET, POST | `/api/clientes` | ADMIN |
| GET | `/api/clientes/{id}` | ADMIN |
| PUT | `/api/clientes/{id}/vip?valor=true` | ADMIN |
| POST | `/api/reservas` | CLIENTE, ADMIN |
| GET | `/api/reservas` | ADMIN |
| GET | `/api/reservas/mias` | CLIENTE, ADMIN |
| GET | `/api/reservas/{id}` | CLIENTE (solo las suyas), ADMIN |
