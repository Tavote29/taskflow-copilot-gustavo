# Arquitectura de TaskFlow

Este documento es una guía rápida para desarrolladores nuevos. TaskFlow es una API Spring Boot organizada por capas y con una UI estática servida desde la misma aplicación.

## Capas y paquetes

El código de producción está bajo `src/main/java/com/taskflow/`:

- `controller`: expone los endpoints HTTP. `TaskController` recibe y valida DTOs, traduce la petición a una operación de aplicación y devuelve DTOs; las entidades no salen directamente por la API.
- `dto`: define los contratos HTTP. `TaskRequest` y `TaskResponse` son records; `TaskRequest` contiene validaciones de forma con Bean Validation.
- `service`: coordina casos de uso. `TaskService` trabaja con tareas y `ProjectService` con proyectos, sin depender de detalles HTTP.
- `model`: contiene las entidades y reglas del dominio. `Task`, `Project` y `User` se persisten con JPA, pero `Task` también contiene comportamiento e invariantes.
- `mapper`: contiene conversiones manuales entre DTOs y entidades. `TaskMapper` evita que la entidad se exponga al controlador.
- `repository`: contiene contratos Spring Data JPA. `TaskRepository`, `ProjectRepository` y `UserRepository` abstraen el acceso a la base de datos.
- `exception`: contiene excepciones del dominio y de casos no encontrados.
- `advice`: contiene `GlobalExceptionHandler`, que transforma excepciones en respuestas JSON uniformes.
- `config` y `security`: configuran Spring Security, JWT, CORS y autenticación.

La aplicación principal está en `src/main/java/com/taskflow/TaskflowApiApplication.java`. Los recursos web de la UI viven en `src/main/resources/static/`.

## Recorrido de `POST /projects/{projectId}/tasks`

El recorrido completo es el siguiente:

1. **Entrada HTTP y validación.** `TaskController.createTask()` está definido en `src/main/java/com/taskflow/controller/TaskController.java`. Recibe `projectId` desde la ruta y un `TaskRequest` desde el cuerpo. `@Valid` valida `title` y `priority` antes de llamar al servicio; los errores de forma se convierten en 400 por `GlobalExceptionHandler`, definido en `src/main/java/com/taskflow/advice/GlobalExceptionHandler.java`.

2. **Comprobación del proyecto.** El controlador llama a `ProjectService.buscarPorId(projectId)`, implementado en `src/main/java/com/taskflow/service/ProjectService.java`. Si el `Optional` está vacío, lanza `ProjectNotFoundException` y la respuesta es 404. Esta comprobación distingue entre un proyecto inexistente y un proyecto existente sin tareas.

3. **Creación del caso de uso.** El controlador delega en `TaskService.crear(request, projectId)`, cuya implementación está en `src/main/java/com/taskflow/service/TaskService.java`. El servicio no reconstruye reglas ni decide valores por su cuenta: llama a `TaskMapper.aEntidadNueva(...)`.

4. **Mapeo hacia el dominio.** `TaskMapper`, en `src/main/java/com/taskflow/mapper/TaskMapper.java`, pasa los datos del DTO y el `projectId` de la ruta a `Task.crear(...)`. La factory crea una tarea con `id` nulo y estado `TODO`.

5. **Reglas de negocio.** `Task.crear(...)`, en `src/main/java/com/taskflow/model/Task.java`, rechaza una fecha límite pasada y delega en el constructor de rehidratación para validar título y proyecto. El `TaskRequest` valida la forma en `src/main/java/com/taskflow/dto/TaskRequest.java`; las reglas dependientes del contexto o del estado viven en `Task`, no en el controlador.

6. **Persistencia.** `TaskService` llama a `TaskRepository.save(nueva)`, cuyo contrato está en `src/main/java/com/taskflow/repository/TaskRepository.java`. Como la entidad tiene `id` nulo, Hibernate la inserta en la tabla `tasks` mapeada por `Task` en `src/main/java/com/taskflow/model/Task.java`; `GenerationType.IDENTITY` deja que la base de datos asigne el identificador.

7. **Respuesta.** El controlador convierte la entidad guardada mediante `TaskMapper.aResponse(...)`, construye `Location: /tasks/{id}` y devuelve `201 Created` con un `TaskResponse`. La respuesta se mantiene separada de la entidad JPA.

## Dónde viven las reglas de negocio

La regla principal es que el dominio protege sus propios invariantes:

- `Task.crear(...)` crea siempre en `TODO` y no acepta `dueDate` en el pasado.
- El constructor público de `Task` valida título y `projectId` al rehidratar o reconstruir una tarea, pero permite leer tareas antiguas ya vencidas.
- `Task.setStatus(...)` impide pasar a `DONE` sin `assigneeId`.
- `Task.estaVencida()` determina si una tarea con fecha pasada sigue pendiente.

`TaskService` orquesta estas operaciones y traduce `TaskValidationException` a `TaskStateException` cuando una transición de estado debe responder 422. `GlobalExceptionHandler` centraliza la representación HTTP; no duplica las reglas del dominio.

## Seguridad con JWT

La cadena de seguridad se configura en `src/main/java/com/taskflow/config/SecurityConfig.java`:

- La aplicación es stateless: no mantiene sesión de servidor.
- `/auth/**`, `/info`, Swagger, la consola H2 y los archivos públicos de la UI se permiten sin token.
- El resto de las rutas exige autenticación.
- `@EnableMethodSecurity` habilita reglas adicionales como `@PreAuthorize` para operaciones condicionadas por propietario o rol.
- Las contraseñas se validan con `BCryptPasswordEncoder`.
- Los endpoints protegidos usan 401 si falta la autenticación y 403 si el usuario autenticado no tiene permiso.

`JwtAuthenticationFilter`, en `src/main/java/com/taskflow/security/JwtAuthenticationFilter.java`, se ejecuta antes del filtro de usuario y contraseña. Si encuentra `Authorization: Bearer <token>`, llama a `JwtService`, definido en `src/main/java/com/taskflow/security/JwtService.java`, para verificar firma y expiración. Después carga el usuario mediante `UserDetailsService` y coloca sus authorities en el `SecurityContext`. Un token inválido o expirado se responde directamente como 401 porque el filtro corre antes del controlador y del advice.

El login usa el `AuthenticationManager` configurado en `SecurityConfig`; tras validar las credenciales, `JwtService` genera un token cuyo subject es el username. La autorización efectiva usa las authorities cargadas desde la aplicación, no un rol confiado únicamente por el contenido legible del JWT.

## Organización de los tests

Los tests están bajo `src/test/java/com/taskflow/` y se dividen por alcance:

- **Unitarios**, en `src/test/java/com/taskflow/unit/`: prueban clases de dominio sin levantar Spring. `TaskValidationTest`, en `src/test/java/com/taskflow/unit/TaskValidationTest.java`, verifica las fronteras de las reglas de `Task.crear(...)` con JUnit 5.
- **Slice web**, en `src/test/java/com/taskflow/slice/`: prueban controladores, serialización, validación y advice con `@WebMvcTest`. `TaskControllerTest`, en `src/test/java/com/taskflow/slice/TaskControllerTest.java`, usa `MockMvc` y mocks de `TaskService` y `ProjectService`; desactiva los filtros para aislar la capa web.
- **Slice de persistencia**, en `src/test/java/com/taskflow/slice/`: `TaskRepositoryTest`, en `src/test/java/com/taskflow/slice/TaskRepositoryTest.java`, usa `@DataJpaTest` para verificar queries derivadas y el mapeo JPA de los repositorios.
- **Integración**, en `src/test/java/com/taskflow/integration/`: `SecurityRulesTest`, `FlujoCompletoE2ETest`, `AuthControllerTest`, `InfoControllerTest` y `TaskflowApiApplicationTests` levantan más contexto para comprobar seguridad, autenticación y recorridos completos. Las pruebas que requieren infraestructura externa se identifican como `*IT.java`, por ejemplo `TaskRepositoryPostgresIT.java`.

La regla práctica es probar cada responsabilidad en su nivel: dominio sin Spring, web con mocks, persistencia con `@DataJpaTest` e integración solo cuando se necesita la aplicación completa.
