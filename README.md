# Tutor Virtual ESUCAR — Backend (Spring Boot)

Backend de la app móvil **Tutor Virtual ESUCAR**. Corre en el notebook y el celular se conecta a él por la misma red WiFi.

Proyecto de la **Evaluación Final Transversal (EFT)** de DSY1105 – Desarrollo de Aplicaciones Móviles (Duoc UC).

App móvil (Android): https://github.com/LiryOz/TutorVirtualESUCAR

## Equipo

| Integrante | GitHub |
|---|---|
| Deborah Palma | [Wenchispop](https://github.com/wenchispop) |
| Paola Pozo | [LiryOz](https://github.com/LiryOz) |

## ¿Qué hace?

- **Usuarios** con contraseña cifrada (BCrypt) y token **JWT**: login, registro, recuperar contraseña, modificar
  perfil, cambiar contraseña y, para el administrador, **crear usuarios con cualquier rol**, cambiar roles y eliminar cuentas.
- **Calendario académico 2026** de ESUCAR: todos lo consultan; los docentes lo crean, editan y eliminan.

Las tareas, los hitos, sus comentarios y los archivos (PDF, Word, fotos) **no** están aquí: se guardan en el celular
(Room y carpeta privada de la app).

## Usuarios de prueba

Se crean al iniciar con la base de datos vacía.

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | `admin@esucar.cl` | `Admin2026` |
| PROFESOR_GUIA | `profesor@esucar.cl` | `Profe2026` |
| ESTUDIANTE | `estudiante@esucar.cl` | `Alumno2026` |
| VISITA (solo mirar, para demos) | `visita@esucar.cl` | `Visita2026` |

### Los 4 roles

| Rol | Qué puede hacer |
|---|---|
| **ESTUDIANTE** | Consulta el calendario y modifica su propio perfil. |
| **PROFESOR_GUIA** | Además crea, edita y elimina actividades del calendario. |
| **ADMIN** | Además crea usuarios, cambia roles y elimina cuentas. No puede cambiar su propio rol ni eliminarse. |
| **VISITA** | Solo consulta: no puede modificar nada, ni su perfil. |

## Endpoints

| Método | Ruta | Quién |
|---|---|---|
| GET | `/api/v1/salud` | Todos |
| POST | `/api/v1/auth/iniciar-sesion` · `/registro` · `/recuperar` · `/restablecer` | Todos |
| GET | `/api/v1/usuarios/me` | Con sesión |
| PUT | `/api/v1/usuarios/me` · `/api/v1/usuarios/me/password` | Con sesión, excepto VISITA |
| GET · POST · PUT `/{id}/rol` · DELETE `/{id}` | `/api/v1/usuarios` | ADMIN (POST crea un usuario con el rol elegido) |
| GET | `/api/v1/calendario` | Con sesión |
| POST · PUT `/{id}` · DELETE `/{id}` | `/api/v1/calendario` | PROFESOR_GUIA, ADMIN |

Los errores siempre llegan como `{"status": 400, "mensaje": "...", "campos": {...}}`.
Los permisos de cada ruta están en `config/SecurityConfig.java`.

Ejemplo — el administrador crea un profesor guía:

```http
POST /api/v1/usuarios
Authorization: Bearer <token del admin>
Content-Type: application/json

{"nombre": "Carlos Profesor", "rut": "12345678-5", "correo": "carlos@esucar.cl",
 "password": "Profe2026", "rol": "PROFESOR_GUIA"}
```

Respuestas: `201` creado · `400` datos inválidos (RUT, contraseña, falta asignatura si es ESTUDIANTE) ·
`409` correo o RUT ya registrados · `403` si no es ADMIN.

## Tecnologías

- Java 17, Spring Boot 4
- Spring Web MVC, Spring Security, Bean Validation
- Spring Data JPA + H2 (base de datos en archivo)
- JJWT (tokens JWT) y BCrypt (contraseñas)
- Lombok
- springdoc-openapi (Swagger UI)

## Cómo ejecutar

1. Clonar el repositorio:
   ```
   git clone https://github.com/wenchispop/backend-springboot.git
   ```
2. Dentro de la carpeta ejecutar:
   ```bash
   ./mvnw spring-boot:run
   ```
   También se puede ejecutar `TutorVirtualBackendApplication` desde IntelliJ.
3. Comprobar que funciona: `http://localhost:8080/api/v1/salud` → `{"mensaje":"OK"}`
4. Probar los endpoints: `http://localhost:8080/swagger-ui.html` (botón **Authorize** para pegar el token).

La base de datos H2 queda en la carpeta `./data`. Para volver a los datos iniciales, detén el backend y borra esa carpeta.

### Conectar el celular por WiFi

1. Busca la IP del notebook con `ipconfig` (Adaptador Wi-Fi → Dirección IPv4, por ejemplo `192.168.1.83`).
2. Abre el puerto en el firewall (en PowerShell como administrador, una sola vez):
   ```
   netsh advfirewall firewall add rule name="TutorVirtual backend 8080" dir=in action=allow protocol=TCP localport=8080
   ```
3. En la app, en el login: **"Servidor: ... · Cambiar"**, escribe la IP y toca **Guardar y probar**.

`server.address=0.0.0.0` en `application.properties` hace que el backend acepte conexiones de otros equipos de la
red, no solo del notebook.

## Estructura del proyecto

```
src/main/java/cl/duoc/tutorvirtual/backend/
├── config/        ← seguridad (quién usa cada ruta), BCrypt, datos iniciales
├── controllers/   ← rutas de la API (Auth, Usuario, Calendario)
├── dtos/          ← forma del JSON que entra y sale
├── enums/         ← Rol, Asignatura, CategoriaEvento
├── exceptions/    ← errores → JSON con "mensaje"
├── filters/       ← lee el token JWT de cada petición
├── models/        ← tablas: Usuario, EventoCalendario
├── repositories/  ← consultas a la base de datos
└── services/      ← reglas del negocio (login, usuarios, calendario, JWT, RUT)
```

## Evidencia colaborativa

- Commits por integrante: https://github.com/wenchispop/backend-springboot/commits
- Planificación en Trello: https://trello.com/invite/b/6b20b316acd416accc1aea43/ATTIc9f194bcf9811a46e3ba9c1dcf4db6c2A8FA4144/aplicacion-tutorvirtualesucar

## Notas

- La recuperación de contraseña devuelve el código en la respuesta (`codigoDemo`) porque el proyecto no tiene servidor
  de correo. En un sistema real se enviaría por email.
- Hay una explicación paso a paso en `GUIA_DEL_PROYECTO.md`, en el repositorio de la app.

## Archivos generados con IA

- Creado: `src/main/java/cl/duoc/tutorvirtual/backend/dtos/NuevoUsuarioDTO.java`
- Modificados: `controllers/UsuarioController.java` (endpoint `POST /api/v1/usuarios`) y
  `services/UsuarioService.java` (método `crear`)
