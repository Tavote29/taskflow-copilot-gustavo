# Copilot CLI Session

> [!NOTE]
> - **Session ID:** `e2c2244f-e347-41a0-a030-815565bd79c5`  
> - **Started:** 8/12/2026, 1:02:27 p.m.  
> - **Duration:** 52s  
> - **Exported:** 8/12/2026, 1:03:20 p.m.  

---

<sub>1s</sub>

### User

Lee specs/summary.md, la sección Casos sin test de evidencia/dia4/revision.md y los tests de GET /projects/{id}/summary. Escribe los tests que falten y corre mvn -q test.

---

<sub>3s</sub>

### `skill`

**crear-endpoint-taskflow**

<details>
<summary>Arguments</summary>

```json
{
  "skill": "crear-endpoint-taskflow"
}
```

</details>

```
Skill "crear-endpoint-taskflow" loaded successfully. Follow the instructions in the skill context.

[cost: 0% used · $0.30 left]
```


---

<sub>7s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\specs\\summary.md.**

`C:\Users\gusta\taskflow-copilot-gustavo\specs\summary.md`

<details>
<summary>53 lines</summary>

````
## Qué se pide

Un endpoint nuevo, `GET /projects/{id}/summary`, que resume un proyecto: **cuántas tareas tiene en
cada estado y cuántas están vencidas**. Sirve para pintar un tablero sin descargar todas las tareas del
proyecto. Pide el token de `POST /auth/login`, como todo lo que no es público.

## Respuesta 200

```json
{
  "projectId": 2,
  "projectName": "App Móvil",
  "totalTasks": 4,
  "byStatus": { "TODO": 1, "IN_PROGRESS": 2, "DONE": 1 },
  "overdue": 1
}
```

| Campo | Tipo | Qué es |
|---|---|---|
| `projectId` | número | el `id` del proyecto pedido |
| `projectName` | texto | el `name` del proyecto |
| `totalTasks` | número | cuántas tareas tiene el proyecto |
| `byStatus` | objeto | una clave por cada valor de `TaskStatus` (`TODO`, `IN_PROGRESS`, `DONE`), **siempre las tres**, aunque valgan 0 |
| `overdue` | número | cuántas tareas del proyecto cumplen `Task.estaVencida()` |

## Reglas

1. **Vencida** es exactamente lo que ya dice `Task.estaVencida()`: tiene fecha límite, la fecha ya pasó y
   el estado no es `DONE`. Se reutiliza ese método; no se reescribe la regla en el servicio.
2. Un proyecto **sin tareas** responde 200 con `totalTasks` 0, las tres claves de `byStatus` en 0 y `overdue` 0.
3. Un proyecto **que no existe** responde **404** con el `ErrorResponse` uniforme de siempre
   (`ProjectNotFoundException`, igual que `GET /projects/{id}`).
4. **Sin token** responde **401**, como todo lo que no es público.
5. Cualquier usuario autenticado puede pedir el resumen de cualquier proyecto (igual que `GET /projects/{id}/tasks`).

## Resultado esperado con la semilla del perfil `h2`

| Petición | `totalTasks` | `byStatus` | `overdue` |
|---|---|---|---|
| `GET /projects/1/summary` | 5 | `TODO` 3 · `IN_PROGRESS` 1 · `DONE` 1 | 0 (la tarea 2 tiene fecha pasada, pero está `DONE`) |
| `GET /projects/2/summary` | 4 | `TODO` 1 · `IN_PROGRESS` 2 · `DONE` 1 | 1 (la tarea 7) |
| `GET /projects/3/summary` | 0 | `TODO` 0 · `IN_PROGRESS` 0 · `DONE` 0 | 0 |
| `GET /projects/99/summary` | — | — | 404 |

Si antes de probar creaste tareas en un proyecto (por la UI o con el servidor MCP), `totalTasks` y
`TODO` de ese proyecto suben en la misma cantidad. Al reiniciar la app con el perfil `h2` vuelven a
ser los de la tabla.

## Cómo se construye (convenciones de TaskFlow)

- DTO de salida: un `record` en `com.taskflow.dto`, `ProjectSummaryResponse`.
- La lógica de conteo va en el servicio (`ProjectService`), no en el controller.
- El controller solo traduce HTTP: busca el proyecto (404 si no existe) y delega.
- Tests:
  - **unit** del servicio con Mockito: un proyecto con tareas en los tres estados y una vencida; un proyecto sin tareas.
  - **slice** `@WebMvcTest` del controller: 200 con el JSON de arriba y 404 con un proyecto inexistente.
- `mvn -q test` en verde al terminar, sin modificar tests existentes.

## Criterios de aceptación

- [ ] `GET /projects/2/summary` con el token de `ana` devuelve el JSON del ejemplo.
- [ ] `GET /projects/3/summary` devuelve ceros en los cinco números.
- [ ] `GET /projects/99/summary` devuelve 404.
- [ ] `mvn -q test` en verde: los tests de antes más los nuevos.


[cost: 1% used · $0.30 left]
````

</details>


---

<sub>7s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\evidencia\\dia4\\revision.md.**

`C:\Users\gusta\taskflow-copilot-gustavo\evidencia\dia4\revision.md`

```
File too large to read at once (53.3 KB). Consider using the rg tool to search within the file, or view with view_range to read specific sections.

[cost: 1% used · $0.30 left]
```


---

<sub>7s</sub>

### `glob`

**src/test/java/\*\*/\*{Project,Summary}\*Test.java**

`"src/test/java/**/*{Project,Summary}*Test.java"`

```
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\unit\ProjectSummaryServiceTest.java
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\slice\ProjectControllerTest.java

[cost: 1% used · $0.30 left]
```


---

<sub>7s</sub>

### `glob`

**src/test/java/\*\*/\*Summary\***

`"src/test/java/**/*Summary*"`

```
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\unit\ProjectSummaryServiceTest.java
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java

[cost: 1% used · $0.30 left]
```


---

<sub>10s</sub>

### `rg`

**Casos sin test**

`"Casos sin test" (evidencia\dia4\revision.md)`

````
[grep content: 22 matches across 1 file(s) under C:/Users/gusta/taskflow-copilot-gustavo/evidencia/dia4; delimited groups]

revision.md (22 match(es)):
  1358- ```
  1359- 
  1360- </details>
  1361- 
  1362- 
  1363- ---
  1364- 
  1365- <sub>27s</sub>
  1366- 
  1367- ### Copilot
  1368- 
  1369- | # | Gravedad | Archivo:línea | Punto de la checklist | Qué pasa | Qué harías |
  1370- |---|---|---|---|---|---|
  1371- | 1 | Sugerencia | `src/test/java/com/taskflow/slice/ProjectSummaryControllerTest.java:25` | Tests que prueban algo | El slice desactiva los filtros, así que no comprueba el 401 sin token ni que un usuario autenticado pueda consultar un proyecto ajeno. La configuración actual exige autenticación para esta ruta y no limita el acceso por dueño. | Añadir cobertura de esos dos casos de seguridad. |
  1372- 
  1373: **Casos sin test:** petición sin token (401); usuario autenticado que consulta un proyecto que no es suyo. Los demás casos especificados sí tienen cobertura: tareas en los tres estados con vencimiento, proyecto sin tareas, respuesta 200 y proyecto inexistente con 404.
  1374- 
  1375- Veredicto: APROBADO
  1376- 
  1377- ---
  1378- 
  1379- <sub>Generated by [GitHub Copilot CLI](https://github.com/features/copilot/cli)</sub>

[cost: 1% used · $0.30 left]
````


---

<sub>10s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\test\\java\\com\\taskflow\\unit\\ProjectSummaryServiceTest.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\unit\ProjectSummaryServiceTest.java`

<details>
<summary>55 lines</summary>

```
package com.taskflow.unit;

import com.taskflow.dto.ProjectSummaryResponse;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Project;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.UserRepository;
import com.taskflow.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Map;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectSummaryServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectService service;

    private final Project proyecto = new Project(2L, "App Móvil", "Descripción", 1L, null);

    @Test
    void resumen_cuentaPorEstadoYVencidas() throws TaskValidationException {
        when(taskRepository.findByProjectId(2L)).thenReturn(List.of(
                tarea(1L, TaskStatus.TODO, LocalDate.now().minusDays(1)),
                tarea(2L, TaskStatus.IN_PROGRESS, null),
                tarea(3L, TaskStatus.IN_PROGRESS, null),
                tarea(4L, TaskStatus.DONE, LocalDate.now().minusDays(1))));

        assertEquals(new ProjectSummaryResponse(2L, "App Móvil", 4,
                Map.of("TODO", 1L, "IN_PROGRESS", 2L, "DONE", 1L), 1),
                service.resumen(proyecto));
    }

    @Test
    void resumen_proyectoSinTareas_devuelveCerosEnTodosLosEstados() {
        when(taskRepository.findByProjectId(2L)).thenReturn(List.of());

        assertEquals(new ProjectSummaryResponse(2L, "App Móvil", 0,
                Map.of("TODO", 0L, "IN_PROGRESS", 0L, "DONE", 0L), 0),
                service.resumen(proyecto));
    }

    private Task tarea(Long id, TaskStatus status, LocalDate dueDate) throws TaskValidationException {
        return new Task(id, "Tarea " + id, "Descripción", status, Priority.MED, 2L, 1L, dueDate);
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>10s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\test\\java\\com\\taskflow\\slice\\ProjectSummaryControllerTest.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java`

<details>
<summary>53 lines</summary>

```
package com.taskflow.slice;

import com.taskflow.controller.ProjectController;
import com.taskflow.dto.ProjectSummaryResponse;
import com.taskflow.model.Project;
import com.taskflow.security.JwtAuthenticationFilter;
import com.taskflow.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProjectController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProjectSummaryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void getResumen_proyectoExistente_devuelve200ConCadaCampo() throws Exception {
        when(projectService.buscarPorId(2L))
                .thenReturn(Optional.of(new Project(2L, "App Móvil", "Descripción", 1L, null)));
        when(projectService.resumen(any(Project.class))).thenReturn(new ProjectSummaryResponse(
                2L, "App Móvil", 4, Map.of("TODO", 1L, "IN_PROGRESS", 2L, "DONE", 1L), 1));

        mockMvc.perform(get("/projects/2/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(2))
                .andExpect(jsonPath("$.projectName").value("App Móvil"))
                .andExpect(jsonPath("$.totalTasks").value(4))
                .andExpect(jsonPath("$.byStatus.TODO").value(1))
                .andExpect(jsonPath("$.byStatus.IN_PROGRESS").value(2))
                .andExpect(jsonPath("$.byStatus.DONE").value(1))
                .andExpect(jsonPath("$.overdue").value(1));
    }

    @Test
    void getResumen_proyectoInexistente_devuelve404() throws Exception {
        when(projectService.buscarPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/projects/99/summary"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>10s</sub>

### `rg`

**summary|Resumen|resumen**

`"summary|Resumen|resumen" in *.java (src\test\java)`

<details>
<summary>10 matches</summary>

```
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\unit\ProjectSummaryServiceTest.java:44:    void resumen_cuentaPorEstadoYVencidas() throws TaskValidationException {
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\unit\ProjectSummaryServiceTest.java:53:                service.resumen(proyecto));
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\unit\ProjectSummaryServiceTest.java:57:    void resumen_proyectoSinTareas_devuelveCerosEnTodosLosEstados() {
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\unit\ProjectSummaryServiceTest.java:62:                service.resumen(proyecto));
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java:38:    void getResumen_proyectoExistente_devuelve200ConCadaCampo() throws Exception {
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java:41:        when(projectService.resumen(any(Project.class))).thenReturn(new ProjectSummaryResponse(
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java:44:        mockMvc.perform(get("/projects/2/summary"))
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java:56:    void getResumen_proyectoInexistente_devuelve404() throws Exception {
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java:59:        mockMvc.perform(get("/projects/99/summary"))

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>13s</sub>

### `rg`

**401|unauthorized|Authorization|Bearer|JwtAuthenticationFilter|@SpringBootTest|@WebMvcTest**

`"401|unauthorized|Authorization|Bearer|JwtAuthenticationFilter|@SpringBootTest|@WebMvcTest" in *.java (src\test\java)`

<details>
<summary>57 matches</summary>

```
[grep content: 48 matches across 8 file(s) under C:/Users/gusta/taskflow-copilot-gustavo/src/test/java/com/taskflow; delimited groups]

slice/ProjectSummaryControllerTest.java (3 match(es)):
  6: import com.taskflow.security.JwtAuthenticationFilter;
  24: @WebMvcTest(ProjectController.class)
  35:     private JwtAuthenticationFilter jwtAuthenticationFilter;

slice/ProjectControllerTest.java (5 match(es)):
  9: import com.taskflow.security.JwtAuthenticationFilter;
  37:  * @WebMvcTest + @MockitoBean del service + addFilters=false + @MockitoBean del filtro JWT.
  39:  * La seguridad (owner/ADMIN en el DELETE, 401/403) NO se prueba aquí: vive en integration/SecurityRulesTest
  48: @WebMvcTest(ProjectController.class)
  59:     private JwtAuthenticationFilter jwtAuthenticationFilter;

integration/InfoControllerTest.java (4 match(es)):
  19:  * @SpringBootTest + MockMvc, perfil test (H2 en memoria). Se escribe PRIMERO, con la expectativa
  21:  * anyRequest().authenticated() y responde 401 -> el test ROJO obliga a añadir el permitAll (TDD
  26: @SpringBootTest
  36:         // SIN header Authorization: /info debe ser público (permitAll). Si falta la regla -> 401 y el test cae.

integration/FlujoCompletoE2ETest.java (9 match(es)):
  20:  * FlujoCompletoE2ETest — el test de INTEGRACIÓN de verdad. @SpringBootTest levanta TODO el contexto
  28: @SpringBootTest
  63:         String bearer = "Bearer " + token;
  65:         // 3) CREAR PROYECTO (con Bearer) -> extraer su id.
  67:                         .header("Authorization", bearer)
  87:                         .header("Authorization", bearer)
  97:                         .header("Authorization", bearer)
  104:         mockMvc.perform(get("/projects/" + proyectoId + "/tasks").header("Authorization", bearer))
  110:         mockMvc.perform(get("/tasks").header("Authorization", bearer))

slice/TaskControllerTest.java (9 match(es)):
  11: import com.taskflow.security.JwtAuthenticationFilter;
  43:  * TaskControllerTest — SLICE web. El CRUD no necesita un @SpringBootTest lento: le basta
  44:  * @WebMvcTest. Aquí NO se levanta JPA, ni el seeder, ni la seguridad real: solo la
  48:  *   1. @WebMvcTest(TaskController.class) -> levanta SOLO la capa web de este controller.
  51:  *      donde vive, en integration/. Sin esto, el slice aplica la seguridad default de Boot y TODO da 401.
  53:  * Tropiezo típico: el slice ESCANEA los Filter @Component, y JwtAuthenticationFilter arrastra
  55:  * @MockitoBean JwtAuthenticationFilter (se mockea el filtro para que el slice no cargue sus dependencias).
  62: @WebMvcTest(TaskController.class)
  77:     private JwtAuthenticationFilter jwtAuthenticationFilter;

integration/AuthControllerTest.java (4 match(es)):
  22:  * seguridad + JPA + advice reales; por eso VIVEN en integration/. @SpringBootTest + MockMvc, perfil
  25: @SpringBootTest
  91:     void login_passwordMalo_devuelve401() throws Exception {
  100:                 .andExpect(jsonPath("$.status").value(401));

integration/SecurityRulesTest.java (13 match(es)):
  26:  * Cierra la tabla 401 vs 403 con evidencia (sin token 401; con token 200; luis no-owner 403; owner/admin
  29: @SpringBootTest
  52:      * Rutas protegidas SIN token -> 401, en un solo parametrizado. Cada ruta
  55:     @ParameterizedTest(name = "GET {0} sin token → 401")
  57:     void rutaProtegida_sinToken_devuelve401(String ruta) throws Exception {
  65:         mockMvc.perform(get("/projects").header("Authorization", "Bearer " + token))
  71:         // luis (USER) no es owner del proyecto 1 (es de ana) ni ADMIN -> 403 (NO 401: la API sabe quién es).
  73:         mockMvc.perform(delete("/projects/1").header("Authorization", "Bearer " + token))
  80:         mockMvc.perform(delete("/projects/1").header("Authorization", "Bearer " + token))
  87:         mockMvc.perform(delete("/projects/1").header("Authorization", "Bearer " + token))
  93:      * JWT; el try/catch del filtro responde 401 (no 500).
  96:     void getProjects_conTokenManipulado_devuelve401() throws Exception {
  102:         mockMvc.perform(get("/projects").header("Authorization", "Bearer " + manipulado))

integration/TaskflowApiApplicationTests.java:13: @SpringBootTest

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>13s</sub>

### `glob`

**src/main/java/com/taskflow/security/\*.java**

`"src/main/java/com/taskflow/security/*.java"`

```
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\security\ProjectSecurity.java
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\security\JwtService.java
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\security\JwtAuthenticationFilter.java

[cost: 1% used · $0.30 left]
```


---

<sub>13s</sub>

### `glob`

**src/test/java/com/taskflow/\*\*/\*Security\*Test.java**

`"src/test/java/com/taskflow/**/*Security*Test.java"`

```
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\integration\SecurityRulesTest.java

[cost: 1% used · $0.30 left]
```


---

<sub>13s</sub>

### `glob`

**src/main/java/com/taskflow/\*\*/\*Security\*.java**

`"src/main/java/com/taskflow/**/*Security*.java"`

```
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\security\ProjectSecurity.java
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\config\SecurityConfig.java

[cost: 1% used · $0.30 left]
```


---

<sub>15s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\test\\java\\com\\taskflow\\integration\\SecurityRulesTest.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\integration\SecurityRulesTest.java`

<details>
<summary>95 lines</summary>

```
package com.taskflow.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * SecurityRulesTest — INTEGRACIÓN: la seguridad se prueba DONDE VIVE (decisión de diseño: el
 * slice NO prueba seguridad — la prueba el contexto completo con token real). Patrón: TOKEN
 * REAL en el setup (login vía MockMvc contra los usuarios semilla) con el helper tokenDe. NO se usa
 * @WithMockUser porque brincaría el filtro JWT, justo la pieza que se quiere probar.
 *
 * Cierra la tabla 401 vs 403 con evidencia (sin token 401; con token 200; luis no-owner 403; owner/admin
 * 204), más un parametrizado de rutas protegidas sin token.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityRulesTest {

    @Autowired
    private MockMvc mockMvc;

    /** Helper: login real contra un usuario semilla; devuelve su JWT. */
    private String tokenDe(String username, String password) throws Exception {
        String body = """
                { "username": "%s", "password": "%s" }
                """.formatted(username, password);
        String json = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.token");
    }

    /**
     * Rutas protegidas SIN token -> 401, en un solo parametrizado. Cada ruta
     * es un test independiente en el reporte; añadir una ruta protegida = añadir un string, no un método.
     */
    @ParameterizedTest(name = "GET {0} sin token → 401")
    @ValueSource(strings = {"/projects", "/tasks", "/projects/1/tasks"})
    void rutaProtegida_sinToken_devuelve401(String ruta) throws Exception {
        mockMvc.perform(get(ruta))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getProjects_conTokenDeAna_devuelve200() throws Exception {
        String token = tokenDe("ana", "ana123");
        mockMvc.perform(get("/projects").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void deleteProject_comoLuisNoOwner_devuelve403() throws Exception {
        // luis (USER) no es owner del proyecto 1 (es de ana) ni ADMIN -> 403 (NO 401: la API sabe quién es).
        String token = tokenDe("luis", "luis123");
        mockMvc.perform(delete("/projects/1").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteProject_comoAnaOwner_devuelve204() throws Exception {
        String token = tokenDe("ana", "ana123");
        mockMvc.perform(delete("/projects/1").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteProject_comoAdmin_devuelve204() throws Exception {
        String token = tokenDe("admin", "admin123");
        mockMvc.perform(delete("/projects/1").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    /**
     * Token MANIPULADO: se altera un carácter de la firma. El parser lanza DENTRO del filtro
     * JWT; el try/catch del filtro responde 401 (no 500).
     */
    @Test
    void getProjects_conTokenManipulado_devuelve401() throws Exception {
        String token = tokenDe("ana", "ana123");
        String[] parts = token.split("\\.");
        char[] firma = parts[2].toCharArray();
        firma[0] = (firma[0] == 'A') ? 'B' : 'A';
        String manipulado = parts[0] + "." + parts[1] + "." + new String(firma);
        mockMvc.perform(get("/projects").header("Authorization", "Bearer " + manipulado))
                .andExpect(status().isUnauthorized());
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>15s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\test\\java\\com\\taskflow\\integration\\AuthControllerTest.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\integration\AuthControllerTest.java`

<details>
<summary>89 lines</summary>

```
package com.taskflow.integration;

import com.taskflow.model.User;
import com.taskflow.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * AuthControllerTest — INTEGRACIÓN (register/login sobre el contexto completo). SON integración: tocan
 * seguridad + JPA + advice reales; por eso VIVEN en integration/. @SpringBootTest + MockMvc, perfil
 * test (H2 en memoria), @Transactional.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Test
    void register_usuarioNuevo_devuelve201HasheaYNoDevuelvePassword() throws Exception {
        String body = """
                {
                  "username": "carla",
                  "email": "carla@taskflow.dev",
                  "password": "carla123"
                }
                """;

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("carla"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        User guardado = userRepository.findByUsername("carla").orElseThrow();
        assertThat(guardado.getPasswordHash()).startsWith("$2");
        assertThat(guardado.getPasswordHash()).isNotEqualTo("carla123");
    }

    @Test
    void register_usernameDuplicado_devuelve409() throws Exception {
        String body = """
                {
                  "username": "ana",
                  "email": "otra-ana@taskflow.dev",
                  "password": "otro-pass"
                }
                """;

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void login_credencialesValidas_devuelve200ConToken() throws Exception {
        String body = """
                { "username": "ana", "password": "ana123" }
                """;

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(matchesPattern("[^.]+\\.[^.]+\\.[^.]+")));
    }

    @Test
    void login_passwordMalo_devuelve401() throws Exception {
        String body = """
                { "username": "ana", "password": "password-incorrecto" }
                """;

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>15s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\main\\java\\com\\taskflow\\config\\SecurityConfig.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\config\SecurityConfig.java`

<details>
<summary>165 lines</summary>

```
package com.taskflow.config;

import com.taskflow.security.JwtAuthenticationFilter;
import jakarta.servlet.DispatcherType;
import java.util.List;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * SecurityConfig — la configuración de seguridad de la API. Reemplaza CADA default de
 * spring-boot-starter-security:
 *   - la SecurityFilterChain por defecto -> nuestra chain con lambda DSL (moderna: el
 *     WebSecurityConfigurerAdapter MURIÓ en Spring Security 6, los tutoriales viejos no compilan);
 *   - el usuario en memoria -> la tabla users (vía JpaUserDetailsService);
 *   - Basic Auth -> JWT stateless (nuestro JwtAuthenticationFilter).
 *
 * @EnableMethodSecurity habilita @PreAuthorize (la regla de owner en el DELETE de proyectos).
 * Decisión de diseño: reglas por URL para lo GRUESO (aquí) + UN @PreAuthorize para lo DATA-DRIVEN.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * La SecurityFilterChain. ORDEN de los matchers: de lo específico a lo general, y
     * anyRequest().authenticated() SIEMPRE al final (declararlo antes de un permitAll ->
     * IllegalStateException y la app NI ARRANCA).
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF deshabilitado: protege apps con SESIÓN/cookies (un atacante forja requests que
                // viajan con tu cookie). Con token en header no hay cookie que forjar. En una app
                // server-side con sesión NO se deshabilita.
                .csrf(csrf -> csrf.disable())
                // CORS ANTES que todo lo demas: sin esto, un frontend servido en otro origen
                // (localhost:5173, :3000, :4200...) ni siquiera llega. El navegador manda primero
                // un OPTIONS de preflight, ese OPTIONS no lleva token, cae en
                // anyRequest().authenticated() -> 401, y el navegador cancela la peticion real.
                // El sintoma que ve quien programa el front es un error de CORS que no menciona
                // autenticacion por ningun lado. Con .cors(), Spring Security atiende el preflight
                // ANTES de la cadena de autenticacion.
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        // ERROR primero, y no es un detalle: cuando Spring no encuentra un handler
                        // responde 404 y REENVIA a /error. Ese reenvio vuelve a pasar por esta cadena,
                        // /error no estaba permitido, y el resultado era un 401 "No autenticado" para
                        // CUALQUIER ruta mal escrita. Quien se equivocaba en una letra de la URL se
                        // ponia a arreglar su login, que no era el problema. Permitiendo el dispatch
                        // de ERROR, el codigo real (404) llega intacto al cliente.
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        // La UI estática (index.html, register.html,
                        // projects.html, project.html, help.html y sus css/js), que vive
                        // en src/main/resources/static/. Sin esta línea, anyRequest()
                        // .authenticated() devuelve 401 hasta para "/" y el navegador no
                        // llega ni a pintar el login: la UI no se puede servir desde aquí.
                        // Solo GET, y solo la raíz o rutas con extensión — el API no usa
                        // extensiones, así que no hay forma de que choquen.
                        .requestMatchers(HttpMethod.GET,
                                "/", "/*.html", "/css/**", "/js/**", "/favicon.ico").permitAll()
                        // Público: login/registro y las herramientas de doc/consola.
                        .requestMatchers("/auth/**").permitAll()
                        // /info: metadatos del servicio (nombre + versión) — PÚBLICO para el smoke
                        // test de un despliegue (curl http://<host>:8080/info). Sin esta línea
                        // heredaría anyRequest().authenticated() -> 401 sin token, y el smoke test
                        // no podría distinguir "no desplegado" de "desplegado y pidiendo login".
                        .requestMatchers("/info").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        // Todo lo demás exige autenticación (sin token -> 401).
                        .anyRequest().authenticated())
                // Stateless: el servidor no guarda sesión; cada request se autoexplica con su token.
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Sin este entry point, el anónimo recibiría 403; lo forzamos a 401 JSON (la
                // distinción 401 vs 403 depende de esto).
                .exceptionHandling(eh -> eh
                        .authenticationEntryPoint(restAuthenticationEntryPoint())
                        .accessDeniedHandler(restAccessDeniedHandler()))
                // La consola H2 se pinta en un <frame>: permitir same-origin para que no salga en blanco.
                .headers(h -> h.frameOptions(f -> f.sameOrigin()))
                // Nuestro filtro JWT ANTES del de user/password: si hay Bearer válido, ya deja autenticado.
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /**
     * CORS para frontends servidos en otro origen. Origen abierto A PROPOSITO: cada frontend corre en
     * su propio puerto (Vite 5173, CRA 3000, Angular 4200...) y mantener una lista de orígenes
     * sería pelearse con ella a cada cambio.
     *
     * allowCredentials queda en FALSE, y por eso "*" es admisible: el token viaja en la cabecera
     * Authorization, no en una cookie. Si algun dia se pasara a cookies, "*" dejaria de estar
     * permitido por la propia especificacion y habria que enumerar los origenes.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cfg = new CorsConfiguration();
        cfg.setAllowedOriginPatterns(List.of("*"));
        cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cfg.setAllowedHeaders(List.of("*"));
        cfg.setAllowCredentials(false);
        cfg.setMaxAge(3600L);   // el navegador cachea el preflight una hora
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }

    /** BCrypt: salt automático + factor de costo. El mismo password da hashes DISTINTOS -> matches(). */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * AuthenticationManager: Spring lo arma a partir de los
     * beans presentes (nuestro UserDetailsService + PasswordEncoder) en un DaoAuthenticationProvider.
     * Lo usa AuthService.login para verificar credenciales.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Entry point: responde 401 JSON cuando un request SIN autenticación toca un endpoint
     * protegido. "No sé quién eres" -> 401 (autenticación), distinto del 403 (autorización).
     */
    @Bean
    public AuthenticationEntryPoint restAuthenticationEntryPoint() {
        return (request, response, authException) -> {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"status\":401,\"message\":\"No autenticado: falta un token válido.\"}");
        };
    }

    /**
     * Access denied handler: 403 JSON cuando un usuario AUTENTICADO no tiene permiso
     * (la regla @PreAuthorize del owner al borrar un proyecto ajeno). Distinto del 401.
     */
    @Bean
    public AccessDeniedHandler restAccessDeniedHandler() {
        return (request, response, ex) -> {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"status\":403,\"message\":\"Sin permiso para esta operación.\"}");
        };
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>15s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\main\\java\\com\\taskflow\\security\\JwtService.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\security\JwtService.java`

<details>
<summary>86 lines</summary>

```
package com.taskflow.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JwtService — el SERVICIO DE TOKENS. No implementa criptografía: la USA, y la usa bien. jjwt
 * (versión 0.12.6) hace el trabajo pesado; nosotros elegimos qué guardar y cómo validar.
 *
 * Un JWT tiene 3 partes separadas por puntos: header.payload.signature (base64url). El payload es
 * LEGIBLE (base64, NO cifrado) — la firma protege INTEGRIDAD (nadie lo altera sin el secret), no
 * secreto. Regla: NUNCA metas datos sensibles en los claims.
 *
 * Claims que emitimos:
 *   - sub (subject) = el username (a quién identifica el token).
 *   - role          = la authority principal (informativo; la autorización REAL la manda la BD).
 *   - iat (issuedAt) / exp (expiration) = emitido en / expira en (ventana de validez).
 */
@Service
public class JwtService {

    /** Clave HMAC derivada del secret. HS256 exige >= 256 bits (32+ chars) o lanza WeakKeyException. */
    private final SecretKey key;

    /** Vigencia del token en milisegundos (jwt.expiration-ms; 3600000 = 1 h). */
    private final long expirationMs;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-ms}") long expirationMs) {
        // Los bytes UTF-8 del secret son la clave simétrica. En prod el secret vive en una variable de
        // entorno (12-factor), NUNCA en el yml commiteado.
        this.key = io.jsonwebtoken.security.Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    /**
     * Genera un token firmado para un usuario ya autenticado. subject = username; claim 'role' con la
     * primera authority (informativo); iat = ahora, exp = ahora + expirationMs. signWith(key) elige
     * HS256 automáticamente para una clave de 256 bits. compact() serializa a la cadena de 3 partes.
     */
    public String generateToken(UserDetails user) {
        Date ahora = new Date();
        Date expira = new Date(ahora.getTime() + expirationMs);
        String role = user.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("");
        return Jwts.builder()
                .subject(user.getUsername())     // sub
                .claim("role", role)             // claim informativo
                .issuedAt(ahora)                 // iat
                .expiration(expira)              // exp
                .signWith(key)                   // firma HS256 con nuestro secret
                .compact();
    }

    /** Extrae el username (subject) del token. Si el token es inválido/expirado, jjwt LANZA (JwtException). */
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * true si el token es de ESTE usuario y aún no expira. Nota: si el token estuviera expirado,
     * parseClaims ya habría lanzado ExpiredJwtException antes de llegar aquí (el filtro lo captura).
     */
    public boolean isTokenValid(String token, UserDetails user) {
        final String username = extractUsername(token);
        return username.equals(user.getUsername()) && !estaExpirado(token);
    }

    private boolean estaExpirado(String token) {
        return parseClaims(token).getExpiration().before(new Date());
    }

    /**
     * Parsea Y VERIFICA la firma. clockSkewSeconds(60) tolera 60 s de desfase de reloj (típico
     * en Windows): si el desfase es mayor, se arregla el RELOJ, no se sube el skew. Si la
     * firma no cuadra o el token está corrupto/expirado, lanza una subclase de JwtException.
     */
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .clockSkewSeconds(60)
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>15s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\main\\java\\com\\taskflow\\controller\\ProjectController.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\controller\ProjectController.java`

<details>
<summary>134 lines</summary>

```
package com.taskflow.controller;

import com.taskflow.dto.ProjectRequest;
import com.taskflow.dto.ProjectResponse;
import com.taskflow.dto.ProjectSummaryResponse;
import com.taskflow.dto.TaskResponse;
import com.taskflow.exception.ProjectNotFoundException;
import com.taskflow.mapper.ProjectMapper;
import com.taskflow.mapper.TaskMapper;
import com.taskflow.model.Project;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * ProjectController — la puerta HTTP de los proyectos: CRUD completo, en DTOs
 * (ProjectRequest / ProjectResponse); las tareas de un proyecto salen como TaskResponse.
 *
 * Repetición deliberada del patrón de TaskController: mismos gestos (201 + Location, @Valid, 404 vía
 * orElseThrow -> advice). Con el lado Project queda completa la tabla de endpoints de la API (menos /auth/*).
 */
@RestController
@Tag(name = "Projects", description = "CRUD de proyectos y sus tareas. Borrar un proyecto arrastra sus tareas (cascada).")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /** GET /projects — todos los proyectos como ProjectResponse. */
    @Operation(summary = "Lista todos los proyectos",
            description = "Devuelve todos los proyectos como ProjectResponse (lista vacía si no hay ninguno).")
    @GetMapping("/projects")
    public List<ProjectResponse> getProjects() {
        return projectService.listar().stream()
                .map(ProjectMapper::aResponse)
                .toList();
    }

    /** GET /projects/{id} — 200 con ProjectResponse; 404 uniforme si no existe. */
    @Operation(summary = "Obtiene un proyecto por id",
            description = "200 con el ProjectResponse; 404 uniforme si el id no existe.")
    @GetMapping("/projects/{id}")
    public ProjectResponse getProject(@PathVariable("id") Long id) {
        Project proyecto = projectService.buscarPorId(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        return ProjectMapper.aResponse(proyecto);
    }

    /** GET /projects/{id}/summary — resumen de tareas; 404 uniforme si el proyecto no existe. */
    @Operation(summary = "Resume las tareas de un proyecto",
            description = "Devuelve el total, el conteo por estado y las tareas vencidas; 404 si el proyecto no existe.")
    @GetMapping("/projects/{id}/summary")
    public ProjectSummaryResponse getResumen(@PathVariable("id") Long id) {
        Project proyecto = projectService.buscarPorId(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        return projectService.resumen(proyecto);
    }

    /**
     * GET /projects/{id}/tasks — las tareas de un proyecto como TaskResponse. Distinción clave:
     * proyecto inexistente -> 404 (orElseThrow); proyecto sin tareas -> 200 con []. El filtro
     * ?status= es opcional (mismo enum que /tasks). Delega en ProjectService.tareasDe.
     */
    @Operation(summary = "Lista las tareas de un proyecto",
            description = "Tareas del proyecto como TaskResponse; 404 si el proyecto no existe, 200 con [] si no tiene tareas. Filtro opcional ?status=.")
    @GetMapping("/projects/{id}/tasks")
    public List<TaskResponse> getTareasDeProyecto(
            @PathVariable("id") Long id,
            @RequestParam(name = "status", required = false) TaskStatus status) {   // status: opcional
        projectService.buscarPorId(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        List<Task> tareas = projectService.tareasDe(id);
        if (status != null) {                          // filtro opcional por estado
            tareas = tareas.stream().filter(t -> t.getStatus() == status).toList();
        }
        return tareas.stream().map(TaskMapper::aResponse).toList();
    }

    /**
     * POST /projects — 201 + Location a /projects/{id}. @Valid dispara Bean Validation (400 si falla).
     * El owner sale del JWT — el Authentication (inyectado por Spring Security) trae el username
     * del token; el service lo resuelve a ownerId. El dueño es QUIEN crea, no una constante.
     */
    @Operation(summary = "Crea un proyecto",
            description = "El owner se toma del usuario autenticado (el username del JWT).")
    @PostMapping("/projects")
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody ProjectRequest request,
                                                         Authentication authentication) {
        Project creado = projectService.crear(request, authentication.getName());
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/projects/{id}")
                .buildAndExpand(creado.getId())
                .toUri();
        return ResponseEntity.created(location).body(ProjectMapper.aResponse(creado));
    }

    /** PUT /projects/{id} — reemplazo COMPLETO. 200 con ProjectResponse; 404 si no existe. */
    @Operation(summary = "Reemplaza un proyecto",
            description = "Conserva id, owner y createdAt; name y description vienen del cuerpo.")
    @PutMapping("/projects/{id}")
    public ProjectResponse updateProject(@PathVariable("id") Long id,
                                         @Valid @RequestBody ProjectRequest request) {
        Project actualizado = projectService.reemplazar(id, request);
        return ProjectMapper.aResponse(actualizado);
    }

    /**
     * DELETE /projects/{id} — 204 No Content; 404 si no existe. Borra en cascada las tareas del
     * proyecto (regla "no Task sin Project").
     *
     * La regla de negocio, aplicada: @PreAuthorize se evalúa ANTES del método: pasa si el
     * usuario es ADMIN o es el owner del proyecto (bean @projectSecurity, data-driven). Un USER que no
     * es owner -> 403 (la API SÍ sabe quién es, por eso 403 y no 401). Proyecto inexistente ->
     * esOwner devuelve true a propósito para que hable el 404 del servicio.
     */
    @Operation(summary = "Borra un proyecto y sus tareas",
            description = "Solo ADMIN o el owner. Un USER no-owner recibe 403.")
    @PreAuthorize("hasRole('ADMIN') or @projectSecurity.esOwner(#id, authentication.name)")
    @DeleteMapping("/projects/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable("id") Long id) {
        projectService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>25s</sub>

### Copilot

La revisión detecta dos huecos de seguridad, que no pueden cubrirse en el slice actual porque desactiva los filtros. Añadiré una clase de integración nueva para probar el 401 sin token y el acceso autenticado de Luis a un proyecto ajeno, sin tocar pruebas existentes.

---

<sub>25s</sub>

### `apply_patch`

<details>
<summary>Arguments</summary>

```json
"*** Begin Patch\n*** Add File: src/test/java/com/taskflow/integration/ProjectSummarySecurityTest.java\n+package com.taskflow.integration;\n+\n+import com.jayway.jsonpath.JsonPath;\n+import org.junit.jupiter.api.Test;\n+import org.springframework.beans.factory.annotation.Autowired;\n+import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;\n+import org.springframework.boot.test.context.SpringBootTest;\n+import org.springframework.http.MediaType;\n+import org.springframework.test.context.ActiveProfiles;\n+import org.springframework.test.web.servlet.MockMvc;\n+import org.springframework.transaction.annotation.Transactional;\n+\n+import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;\n+import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;\n+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;\n+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;\n+\n+@SpringBootTest\n+@AutoConfigureMockMvc\n+@ActiveProfiles(\"test\")\n+@Transactional\n+class ProjectSummarySecurityTest {\n+\n+    @Autowired\n+    private MockMvc mockMvc;\n+\n+    @Test\n+    void getResumen_sinToken_devuelve401() throws Exception {\n+        mockMvc.perform(get(\"/projects/1/summary\"))\n+                .andExpect(status().isUnauthorized());\n+    }\n+\n+    @Test\n+    void getResumen_usuarioAutenticadoPuedeConsultarProyectoAjeno() throws Exception {\n+        String token = tokenDe(\"luis\", \"luis123\");\n+\n+        mockMvc.perform(get(\"/projects/1/summary\")\n+                        .header(\"Authorization\", \"Bearer \" + token))\n+                .andExpect(status().isOk())\n+                .andExpect(jsonPath(\"$.projectId\").value(1));\n+    }\n+\n+    private String tokenDe(String username, String password) throws Exception {\n+        String body = \"\"\"\n+                { \"username\": \"%s\", \"password\": \"%s\" }\n+                \"\"\".formatted(username, password);\n+        String json = mockMvc.perform(post(\"/auth/login\")\n+                        .contentType(MediaType.APPLICATION_JSON)\n+                        .content(body))\n+                .andExpect(status().isOk())\n+                .andReturn().getResponse().getContentAsString();\n+        return JsonPath.read(json, \"$.token\");\n+    }\n+}\n*** End Patch\n"
```

</details>

```
Added 1 file(s): C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\integration\ProjectSummarySecurityTest.java

[cost: 2% used · $0.29 left]
```


---

<sub>50s</sub>

### `powershell`

**Run the Maven test suite**

<details>
<summary>Arguments</summary>

```json
{
  "command": "mvn -q test",
  "description": "Run the Maven test suite",
  "initial_wait": 180,
  "mode": "sync"
}
```

</details>

<details>
<summary>7 lines</summary>

```
Output too large to read at once (29.8 KB). Saved to: C:\Users\gusta\AppData\Local\Temp\1796756597144-copilot-tool-output-14204-7db18d27-a808-437a-831b-28e0fdd39543.txt
Consider using tools like rg (for searching), head/tail (for viewing start/end), view with view_range (for specific sections), or jq (for JSON) to examine portions of the output.

Preview (first 500 chars):
13:03:05.145 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [com.taskflow.integration.AuthControllerTest]: AuthControllerTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
13:03:05.358 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration com.taskflow.TaskflowApiApplication fo
<shellId: 0 completed with exit code 0>

[cost: 2% used · $0.29 left]
```

</details>


---

<sub>52s</sub>

### Copilot

Añadí los dos casos faltantes en `ProjectSummarySecurityTest`: `getResumen_sinToken_devuelve401` y `getResumen_usuarioAutenticadoPuedeConsultarProyectoAjeno`. No modifiqué pruebas existentes. `mvn -q test` pasó.

---

<sub>Generated by [GitHub Copilot CLI](https://github.com/features/copilot/cli)</sub>
