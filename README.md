# API Segura - Taller de Seguridad Informática

## Descripción
API RESTful segura construida con Spring Boot que implementa autenticación, autorización, control de acceso por roles y múltiples medidas de seguridad.

## Características de Seguridad

### Autenticación y Autorización
- Registro de usuarios con validación de contraseñas
- Login con sesiones (cookies HttpOnly y SameSite)
- Roles: USER y ADMIN
- Lockout automático tras 5 intentos fallidos (15 minutos)

### Medidas de Seguridad
- Hash de contraseñas con BCrypt (cost 12)
- Headers de seguridad: CSP, HSTS, X-Content-Type-Options, Referrer-Policy
- Control de acceso por propiedad (usuarios solo ven sus notas)
- Validación con Jakarta Bean Validation

## Tecnologías
- **Backend:** Spring Boot 3.2.0
- **Seguridad:** Spring Security 6.2.0
- **Base de datos:** H2 (en memoria)
- **Validación:** Jakarta Bean Validation
- **Build:** Gradle

## Cómo Correr la Aplicación

### Requisitos
- Java 17+
- Gradle 7+

### Pasos para ejecutar:

1. **Clonar el repositorio:**
```bash
git clone https://github.com/tu-usuario/api-seguridad-taller.git
cd api-seguridad-taller
```

2. **Ejecutar la aplicación:**
```bash
./gradlew bootRun
```

3. **Acceder a la aplicación:**
La aplicación se ejecuta en: `http://localhost:8081`

### Usuarios Demo

La aplicación utiliza una base de datos H2 en memoria, por lo que necesitas registrar usuarios al iniciar. Puedes usar estos datos de prueba:

**Usuario Regular:**
- Email: `user@demo.com`
- Password: `P4ssw0rd+Larga`
- Admin: `false`

**Usuario Administrador:**
- Email: `admin@demo.com`
- Password: `P4ssw0rd+Larga`
- Admin: `true`

### Registrar usuarios demo:

**Registrar usuario regular:**
```bash
curl -X POST http://localhost:8081/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"user@demo.com","password":"P4ssw0rd+Larga","admin":false}'
```

**Registrar usuario admin:**
```bash
curl -X POST http://localhost:8081/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@demo.com","password":"P4ssw0rd+Larga","admin":true}'
```

## Endpoints

### Autenticación
- `POST /auth/register` - Registro de usuarios
- `POST /login` - Login con sesión
- `GET /auth/me` - Perfil del usuario actual

### Notas (Requiere autenticación)
- `POST /notes` - Crear nota
- `GET /notes` - Listar mis notas
- `GET /notes/{id}` - Obtener nota por ID
- `PUT /notes/{id}` - Actualizar nota
- `DELETE /notes/{id}` - Eliminar nota

### Administración (Solo ADMIN)
- `GET /admin/users` - Listar todos los usuarios

## Pruebas con Postman

### Variables de entorno:
- `baseUrl`: `http://localhost:8081`
- `userEmail`: `user@demo.com`
- `adminEmail`: `admin@demo.com`
- `password`: `P4ssw0rd+Larga`

### Ejemplo de registro:
```json
POST {{baseUrl}}/auth/register
Content-Type: application/json

{
    "email": "user@demo.com",
    "password": "P4ssw0rd+Larga",
    "admin": false
}
```

### Ejemplo de login:
```
POST {{baseUrl}}/login
Content-Type: application/x-www-form-urlencoded

username=user@demo.com&password=P4ssw0rd+Larga
```

## Medidas de Seguridad Implementadas

1. **Contraseñas:** BCrypt con cost 12
2. **Lockout:** 15 minutos tras 5 intentos fallidos  
3. **Cookies:** HttpOnly=true, SameSite=Strict
4. **Headers:** CSP, HSTS, X-Content-Type-Options, Referrer-Policy
5. **Validación:** Jakarta Bean Validation en DTOs
6. **Autorización:** Control por roles y propiedad de recursos

## Casos de Uso Validados

- Registro con validación de email y contraseña fuerte
- Login exitoso con creación de sesión
- Lockout tras múltiples intentos fallidos
- Control de acceso por roles (endpoints admin)
- Ownership de notas (usuarios solo ven sus propias notas)
- Headers de seguridad en todas las respuestas
- Validación de campos en todos los endpoints

---

**Proyecto desarrollado como parte del Taller de Seguridad Informática**