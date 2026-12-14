# Tutor Virtual ESUCAR — Backend (Spring Boot)

Backend de la app móvil **Tutor Virtual ESUCAR** (DSY1105). Corre en el notebook. El celular se conecta a él por
la misma red WiFi.

Hace dos cosas:
- **Usuarios** con contraseña cifrada (BCrypt) y token **JWT**: login, registro, recuperar contraseña, modificar
  perfil, cambiar contraseña y administrar roles.
- **Calendario académico 2026** de ESUCAR: los docentes lo pueden crear, editar y eliminar.

Las tareas y sus archivos (PDF, Word, fotos) **no** están aquí: se guardan en el celular.

Tecnologías: Spring Boot · Spring Security · JPA · H2 · JJWT · Swagger.

## Ejecutar

```bash
./mvnw spring-boot:run
```
También se puede ejecutar `TutorVirtualBackendApplication` desde IntelliJ.

- Comprobar que funciona: `http://localhost:8080/api/v1/salud` → `{"mensaje":"OK"}`
- Probar los endpoints: `http://localhost:8080/swagger-ui.html` (botón **Authorize** para pegar el token)
- La base de datos H2 queda en la carpeta `./data`. Para volver a los datos iniciales, detén el backend y borra esa
  carpeta.

### Conectar el celular por WiFi
1. Busca la IP del notebook con `ipconfig` (Adaptador Wi-Fi → Dirección IPv4, por ejemplo `192.168.1.83`).
2. Abre el puerto en el firewall (en PowerShell como administrador, una sola vez):
   ```
   netsh advfirewall firewall add rule name="TutorVirtual backend 8080" dir=in action=allow protocol=TCP localport=8080
   ```
3. En la app, en el login: **"Servidor: ... · Cambiar"**, escribe la IP y toca **Guardar y probar**.

`server.address=0.0.0.0` en `application.properties` hace que el backend acepte conexiones de otros equipos de la
red, no solo del notebook.

## Usuarios de prueba (se crean al iniciar con la base vacía)

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | `admin@esucar.cl` | `Admin2026` |
| PROFESOR_GUIA | `profesor@esucar.cl` | `Profe2026` |
| ESTUDIANTE | `estudiante@esucar.cl` | `Alumno2026` |
| VISITA (solo mirar, para demos) | `visita@esucar.cl` | `Visita2026` |

## Endpoints

| Método | Ruta | Quién |
|---|---|---|
| GET | `/api/v1/salud` | Todos |
| POST | `/api/v1/auth/iniciar-sesion` · `/registro` · `/recuperar` · `/restablecer` | Todos |
| GET | `/api/v1/usuarios/me` | Con sesión |
| PUT | `/api/v1/usuarios/me` · `/api/v1/usuarios/me/password` | Con sesión, excepto VISITA |
| GET · PUT `/{id}/rol` · DELETE `/{id}` | `/api/v1/usuarios` | ADMIN |
| GET | `/api/v1/calendario` | Con sesión |
| POST · PUT `/{id}` · DELETE `/{id}` | `/api/v1/calendario` | PROFESOR_GUIA, ADMIN |

Los errores siempre llegan como `{"status": 400, "mensaje": "...", "campos": {...}}`.
Los permisos de cada ruta están en `config/SecurityConfig.java`.

## Estructura

```
src/main/java/cl/duoc/tutorvirtual/backend/
├── config/        ← seguridad (quién usa cada ruta), BCrypt, datos iniciales
├── controllers/   ← rutas de la API
├── dtos/          ← forma del JSON que entra y sale
├── enums/         ← Rol, Asignatura, CategoriaEvento
├── exceptions/    ← errores → JSON con "mensaje"
├── filters/       ← lee el token JWT de cada petición
├── models/        ← tablas: Usuario, EventoCalendario
├── repositories/  ← consultas a la base de datos
└── services/      ← reglas del negocio (login, perfil, calendario, JWT, RUT)
```

Hay una explicación paso a paso en `GUIA_DEL_PROYECTO.md`, en el repositorio de la app.
