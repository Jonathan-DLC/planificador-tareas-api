# Escampa API

API REST del planificador de tareas **Escampa**, el proyecto individual del bootcamp **Full Stack Java de Generation Colombia**. Corresponde a la tarea final del Sprint 4: un backend con Spring Boot y una base de datos PostgreSQL que guarda las tareas de cada usuario.

El frontend está en [planificador-tareas-web](https://github.com/Jonathan-DLC/planificador-tareas-web). Sin cuenta sigue guardando las tareas en `localStorage`; con una cuenta, usa esta API.

## Enlaces

| | |
|---|---|
| API publicada (Render) | [escampa-api.onrender.com](https://escampa-api.onrender.com) |
| Documentación interactiva (Swagger UI) | [escampa-api.onrender.com/swagger-ui.html](https://escampa-api.onrender.com/swagger-ui.html) |
| Especificación OpenAPI | [escampa-api.onrender.com/v3/api-docs](https://escampa-api.onrender.com/v3/api-docs) |
| Frontend | [jonathan-dlc.github.io/planificador-tareas-web](https://jonathan-dlc.github.io/planificador-tareas-web/) |

> La API está en el plan gratuito de Render: si nadie la usa durante unos 15 minutos se duerme, y la primera petición tarda cerca de un minuto en despertarla.

## Tecnologías

- Java 25 y Spring Boot 4.2 (Spring Web MVC, Spring Data JPA, Bean Validation)
- Spring Security con OAuth2 Resource Server: tokens JWT firmados con HS256 y contraseñas con BCrypt
- PostgreSQL en [Supabase](https://supabase.com/)
- [springdoc-openapi](https://springdoc.org/) 3.2 para Swagger UI, en lugar de Postman
- JUnit 5, Mockito y MockMvc para las pruebas
- Maven (con el wrapper `mvnw`) y Docker para publicar en [Render](https://render.com/)

## Estructura

```
src/main/java/co/escampa/api/
├── config/       SecurityConfig, CorsConfig, OpenApiConfig, ClockConfig
├── controller/   TaskController, AuthController
├── dto/          TaskRequest, TaskResponse, ImportarTareasRequest, RegistroRequest,
│                 LoginRequest, TokenResponse, UsuarioResponse, ErrorResponse
├── exception/    RecursoNoEncontradoException, ReglaDeNegocioException,
│                 CredencialesInvalidasException, ManejadorDeErrores
├── model/        Task, Usuario y los enums TaskStatus, TaskPriority, TaskCategory
├── repository/   TaskRepository, UsuarioRepository
└── service/      TaskService, AuthService, TokenService
```

- **DTOs como `record`**: las validaciones y sus mensajes en español están en los DTOs de entrada. El mapeo es manual: `TaskResponse.desde(task)` y `request.aEntidad(usuario)`. Ningún controller devuelve una entidad.
- **Services** con inyección por constructor y `@Transactional`; los de solo lectura usan `readOnly`.
- **Controllers** que responden con `ResponseEntity`: 201 con el encabezado `Location` al crear y 204 al eliminar.
- **Errores** con un mismo cuerpo, `ErrorResponse(status, mensaje, campos)`, gracias al `@RestControllerAdvice` `ManejadorDeErrores`.

## Endpoints

| Método | Ruta | Token | Qué hace |
|---|---|---|---|
| POST | `/api/auth/registro` | No | Crea una cuenta (201) y devuelve el token |
| POST | `/api/auth/login` | No | Inicia sesión y devuelve `{ token, expiraEn, usuario }` |
| GET | `/api/tasks` | Sí | Lista las tareas del usuario |
| GET | `/api/tasks/{id}` | Sí | Devuelve una tarea |
| POST | `/api/tasks` | Sí | Crea una tarea (201) |
| POST | `/api/tasks/importar` | Sí | Sube varias tareas de una vez: las que estaban en el navegador (201) |
| PUT | `/api/tasks/{id}` | Sí | Edita una tarea, incluido su estado (`PORHACER` o `DONE`) |
| DELETE | `/api/tasks/{id}` | Sí | Elimina una tarea (204) |

Ejemplo del cuerpo de una tarea:

```json
{
  "name": "Maquetar el encabezado",
  "description": "Logo, fecha y botón de tema, en una sola fila",
  "dueDate": "2026-12-20",
  "status": "PORHACER",
  "priority": "MEDIA",
  "category": "TRABAJO"
}
```

### Reglas

- El nombre lleva entre 3 y 60 caracteres y la descripción hasta 200; la fecha, el estado, la prioridad y la categoría son obligatorios. Son las mismas reglas que valida el formulario del frontend.
- La fecha de entrega no puede ser anterior a hoy, en la zona horaria de Bogotá. Una tarea vencida sí puede editarse si conserva su fecha, y al importar se aceptan tareas vencidas.
- Cada usuario solo ve y modifica sus tareas. Pedir la tarea de otro responde 404, igual que si no existiera.
- Un correo y una contraseña incorrectos responden con el mismo mensaje, para no revelar qué correos tienen cuenta.

### Errores

Todas las respuestas de error tienen el mismo formato:

```json
{
  "status": 400,
  "mensaje": "Revisa los datos enviados",
  "campos": {
    "name": "El nombre debe tener entre 3 y 60 caracteres",
    "dueDate": "La fecha de entrega es obligatoria"
  }
}
```

| Código | Cuándo |
|---|---|
| 400 | Datos inválidos, JSON mal formado, fecha de entrega pasada o correo ya registrado |
| 401 | Falta el token, está alterado o venció, o el correo o la contraseña son incorrectos |
| 404 | La tarea no existe o es de otro usuario |

## Probar la API con Swagger

1. Abre [Swagger UI](https://escampa-api.onrender.com/swagger-ui.html).
2. En **Cuentas**, usa `POST /api/auth/registro` o `POST /api/auth/login` con **Try it out** y copia el `token` de la respuesta.
3. Pulsa **Authorize**, pega el token y confirma.
4. Desde ahí puedes probar todos los endpoints de **Tareas** con tu cuenta.

## Cómo ejecutarlo en tu equipo

Necesitas **Java 25** y una base de datos PostgreSQL: un proyecto gratuito de Supabase o un PostgreSQL local. Maven no hace falta, porque el proyecto trae el wrapper `mvnw`.

1. Clona el repositorio:

   ```bash
   git clone https://github.com/Jonathan-DLC/planificador-tareas-api.git
   cd planificador-tareas-api
   ```

2. Copia `.env.example` como `.env` y completa las variables. El archivo `.env` no se sube al repositorio.

   | Variable | Qué es |
   |---|---|
   | `DB_URL` | URL JDBC de la base, por ejemplo la del *Session pooler* de Supabase: `jdbc:postgresql://aws-0-<región>.pooler.supabase.com:5432/postgres?sslmode=require` |
   | `DB_USUARIO` | Usuario de la base (en Supabase, `postgres.<id-del-proyecto>`) |
   | `DB_CLAVE` | Contraseña de la base |
   | `JWT_SECRETO` | Cadena aleatoria de al menos 32 caracteres para firmar los tokens |

   Para generar `JWT_SECRETO` en PowerShell:

   ```powershell
   [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(48))
   ```

3. Arranca la API. Hibernate crea las tablas `usuarios` y `tasks` la primera vez.

   ```bash
   ./mvnw spring-boot:run        # en Windows: .\mvnw.cmd spring-boot:run
   ```

4. Abre [localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html).

### Pruebas

```bash
./mvnw test
```

Prueban el service de tareas, el de cuentas y la capa web con la seguridad real: sin token, con un token falso, CORS, validaciones y aislamiento entre usuarios. `EscampaApiApplicationTests` arranca la aplicación completa, así que necesita la conexión a la base del archivo `.env`.

## Publicación en Render

El `Dockerfile` compila el proyecto con `mvnw` y lo ejecuta en una imagen solo con el entorno de ejecución de Java 25, limitando la memoria a los 512 MB del plan gratuito. En Render el servicio es un **Web Service** con entorno **Docker**, y sus variables de entorno son `DB_URL`, `DB_USUARIO`, `DB_CLAVE` y `JWT_SECRETO`. El puerto lo asigna Render con la variable `PORT`. Cada push a `main` vuelve a desplegar la API.

## Autor

Jonathan Lozano, proyecto individual del bootcamp Full Stack Java de Generation Colombia.
