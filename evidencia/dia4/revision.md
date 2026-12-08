# Copilot CLI Session

> [!NOTE]
> - **Session ID:** `3c6e7f81-c068-417a-9e87-1132a6eba302`  
> - **Started:** 8/12/2026, 12:59:53 p.m.  
> - **Duration:** 27s  
> - **Exported:** 8/12/2026, 1:00:21 p.m.  

---

<sub>2s</sub>

### User

Revisa evidencia/dia4/summary.diff contra la especificación specs/summary.md.

---

<sub>5s</sub>

### Copilot

Voy a contrastar el diff completo con la especificación y revisar el contexto actual de cada archivo modificado.

---

<sub>5s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\evidencia\\dia4\\summary.diff.**

`C:\Users\gusta\taskflow-copilot-gustavo\evidencia\dia4\summary.diff`

<details>
<summary>266 lines</summary>

```diff
diff --git a/src/main/java/com/taskflow/controller/ProjectController.java b/src/main/java/com/taskflow/controller/ProjectController.java
index bef609e..785f059 100644
--- a/src/main/java/com/taskflow/controller/ProjectController.java
+++ b/src/main/java/com/taskflow/controller/ProjectController.java
@@ -2,6 +2,7 @@ package com.taskflow.controller;
 
 import com.taskflow.dto.ProjectRequest;
 import com.taskflow.dto.ProjectResponse;
+import com.taskflow.dto.ProjectSummaryResponse;
 import com.taskflow.dto.TaskResponse;
 import com.taskflow.exception.ProjectNotFoundException;
 import com.taskflow.mapper.ProjectMapper;
@@ -66,6 +67,16 @@ public class ProjectController {
         return ProjectMapper.aResponse(proyecto);
     }
 
+    /** GET /projects/{id}/summary — resumen de tareas; 404 uniforme si el proyecto no existe. */
+    @Operation(summary = "Resume las tareas de un proyecto",
+            description = "Devuelve el total, el conteo por estado y las tareas vencidas; 404 si el proyecto no existe.")
+    @GetMapping("/projects/{id}/summary")
+    public ProjectSummaryResponse getResumen(@PathVariable("id") Long id) {
+        Project proyecto = projectService.buscarPorId(id)
+                .orElseThrow(() -> new ProjectNotFoundException(id));
+        return projectService.resumen(proyecto);
+    }
+
     /**
      * GET /projects/{id}/tasks — las tareas de un proyecto como TaskResponse. Distinción clave:
      * proyecto inexistente -> 404 (orElseThrow); proyecto sin tareas -> 200 con []. El filtro
diff --git a/src/main/java/com/taskflow/dto/ProjectSummaryResponse.java b/src/main/java/com/taskflow/dto/ProjectSummaryResponse.java
new file mode 100644
index 0000000..7b5a32f
--- /dev/null
+++ b/src/main/java/com/taskflow/dto/ProjectSummaryResponse.java
@@ -0,0 +1,12 @@
+package com.taskflow.dto;
+
+import java.util.Map;
+
+public record ProjectSummaryResponse(
+        Long projectId,
+        String projectName,
+        long totalTasks,
+        Map<String, Long> byStatus,
+        long overdue
+) {
+}
diff --git a/src/main/java/com/taskflow/mapper/ProjectMapper.java b/src/main/java/com/taskflow/mapper/ProjectMapper.java
index 38f44a0..cd23dcf 100644
--- a/src/main/java/com/taskflow/mapper/ProjectMapper.java
+++ b/src/main/java/com/taskflow/mapper/ProjectMapper.java
@@ -1,7 +1,12 @@
 package com.taskflow.mapper;
 
+import com.taskflow.dto.ProjectSummaryResponse;
 import com.taskflow.dto.ProjectResponse;
 import com.taskflow.model.Project;
+import com.taskflow.model.TaskStatus;
+
+import java.util.LinkedHashMap;
+import java.util.Map;
 
 /**
  * ProjectMapper — puente DTO &lt;-&gt; dominio del lado Project. Estático, a mano, sin MapStruct.
@@ -21,4 +26,14 @@ public final class ProjectMapper {
         return new ProjectResponse(p.getId(), p.getName(), p.getDescription(),
                 p.getOwnerId(), p.getCreatedAt());
     }
+
+    /** Conteos calculados -> DTO de salida del resumen del proyecto. */
+    public static ProjectSummaryResponse aResumen(Long projectId, String projectName, long totalTasks,
+                                                   Map<TaskStatus, Long> byStatus, long overdue) {
+        Map<String, Long> estados = new LinkedHashMap<>();
+        for (TaskStatus status : TaskStatus.values()) {
+            estados.put(status.name(), byStatus.get(status));
+        }
+        return new ProjectSummaryResponse(projectId, projectName, totalTasks, estados, overdue);
+    }
 }
diff --git a/src/main/java/com/taskflow/service/ProjectService.java b/src/main/java/com/taskflow/service/ProjectService.java
index b3e9d0f..62b418f 100644
--- a/src/main/java/com/taskflow/service/ProjectService.java
+++ b/src/main/java/com/taskflow/service/ProjectService.java
@@ -1,9 +1,12 @@
 package com.taskflow.service;
 
 import com.taskflow.dto.ProjectRequest;
+import com.taskflow.dto.ProjectSummaryResponse;
 import com.taskflow.exception.ProjectNotFoundException;
+import com.taskflow.mapper.ProjectMapper;
 import com.taskflow.model.Project;
 import com.taskflow.model.Task;
+import com.taskflow.model.TaskStatus;
 import com.taskflow.model.User;
 import com.taskflow.repository.ProjectRepository;
 import com.taskflow.repository.TaskRepository;
@@ -12,7 +15,9 @@ import org.springframework.security.core.userdetails.UsernameNotFoundException;
 import org.springframework.stereotype.Service;
 
 import java.time.LocalDate;
+import java.util.EnumMap;
 import java.util.List;
+import java.util.Map;
 import java.util.Optional;
 
 /**
@@ -60,6 +65,23 @@ public class ProjectService {
         return taskRepository.findByProjectId(projectId);
     }
 
+    /** Resume las tareas del proyecto por estado y cuenta las vencidas según la regla del dominio. */
+    public ProjectSummaryResponse resumen(Project proyecto) {
+        List<Task> tareas = taskRepository.findByProjectId(proyecto.getId());
+        Map<TaskStatus, Long> porEstado = new EnumMap<>(TaskStatus.class);
+        for (TaskStatus status : TaskStatus.values()) {
+            porEstado.put(status, 0L);
+        }
+        long vencidas = 0;
+        for (Task tarea : tareas) {
+            porEstado.compute(tarea.getStatus(), (status, total) -> total + 1);
+            if (tarea.estaVencida()) {
+                vencidas++;
+            }
+        }
+        return ProjectMapper.aResumen(proyecto.getId(), proyecto.getName(), tareas.size(), porEstado, vencidas);
+    }
+
     /**
      * Crea un proyecto (POST): el request trae name y description; el ownerId NO es una constante
      * — se resuelve del USERNAME AUTENTICADO (el que puso el JWT en el
diff --git a/src/test/java/com/taskflow/slice/ProjectSummaryControllerTest.java b/src/test/java/com/taskflow/slice/ProjectSummaryControllerTest.java
new file mode 100644
index 0000000..fa2c85c
--- /dev/null
+++ b/src/test/java/com/taskflow/slice/ProjectSummaryControllerTest.java
@@ -0,0 +1,63 @@
+package com.taskflow.slice;
+
+import com.taskflow.controller.ProjectController;
+import com.taskflow.dto.ProjectSummaryResponse;
+import com.taskflow.model.Project;
+import com.taskflow.security.JwtAuthenticationFilter;
+import com.taskflow.service.ProjectService;
+import org.junit.jupiter.api.Test;
+import org.springframework.beans.factory.annotation.Autowired;
+import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
+import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
+import org.springframework.test.context.bean.override.mockito.MockitoBean;
+import org.springframework.test.web.servlet.MockMvc;
+
+import java.util.Map;
+import java.util.Optional;
+
+import static org.mockito.ArgumentMatchers.any;
+import static org.mockito.Mockito.when;
+import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
+
+@WebMvcTest(ProjectController.class)
+@AutoConfigureMockMvc(addFilters = false)
+class ProjectSummaryControllerTest {
+
+    @Autowired
+    private MockMvc mockMvc;
+
+    @MockitoBean
+    private ProjectService projectService;
+
+    @MockitoBean
+    private JwtAuthenticationFilter jwtAuthenticationFilter;
+
+    @Test
+    void getResumen_proyectoExistente_devuelve200ConCadaCampo() throws Exception {
+        when(projectService.buscarPorId(2L))
+                .thenReturn(Optional.of(new Project(2L, "App Móvil", "Descripción", 1L, null)));
+        when(projectService.resumen(any(Project.class))).thenReturn(new ProjectSummaryResponse(
+                2L, "App Móvil", 4, Map.of("TODO", 1L, "IN_PROGRESS", 2L, "DONE", 1L), 1));
+
+        mockMvc.perform(get("/projects/2/summary"))
+                .andExpect(status().isOk())
+                .andExpect(jsonPath("$.projectId").value(2))
+                .andExpect(jsonPath("$.projectName").value("App Móvil"))
+                .andExpect(jsonPath("$.totalTasks").value(4))
+                .andExpect(jsonPath("$.byStatus.TODO").value(1))
+                .andExpect(jsonPath("$.byStatus.IN_PROGRESS").value(2))
+                .andExpect(jsonPath("$.byStatus.DONE").value(1))
+                .andExpect(jsonPath("$.overdue").value(1));
+    }
+
+    @Test
+    void getResumen_proyectoInexistente_devuelve404() throws Exception {
+        when(projectService.buscarPorId(99L)).thenReturn(Optional.empty());
+
+        mockMvc.perform(get("/projects/99/summary"))
+                .andExpect(status().isNotFound())
+                .andExpect(jsonPath("$.status").value(404));
+    }
+}
diff --git a/src/test/java/com/taskflow/unit/ProjectSummaryServiceTest.java b/src/test/java/com/taskflow/unit/ProjectSummaryServiceTest.java
new file mode 100644
index 0000000..1050f92
--- /dev/null
+++ b/src/test/java/com/taskflow/unit/ProjectSummaryServiceTest.java
@@ -0,0 +1,68 @@
+package com.taskflow.unit;
+
+import com.taskflow.dto.ProjectSummaryResponse;
+import com.taskflow.exception.TaskValidationException;
+import com.taskflow.model.Priority;
+import com.taskflow.model.Project;
+import com.taskflow.model.Task;
+import com.taskflow.model.TaskStatus;
+import com.taskflow.repository.ProjectRepository;
+import com.taskflow.repository.TaskRepository;
+import com.taskflow.repository.UserRepository;
+import com.taskflow.service.ProjectService;
+import org.junit.jupiter.api.Test;
+import org.junit.jupiter.api.extension.ExtendWith;
+import org.mockito.InjectMocks;
+import org.mockito.Mock;
+import org.mockito.junit.jupiter.MockitoExtension;
+
+import java.time.LocalDate;
+import java.util.Map;
+import java.util.List;
+
+import static org.junit.jupiter.api.Assertions.assertEquals;
+import static org.mockito.Mockito.when;
+
+@ExtendWith(MockitoExtension.class)
+class ProjectSummaryServiceTest {
+
+    @Mock
+    private ProjectRepository projectRepository;
+
+    @Mock
+    private TaskRepository taskRepository;
+
+    @Mock
+    private UserRepository userRepository;
+
+    @InjectMocks
+    private ProjectService service;
+
+    private final Project proyecto = new Project(2L, "App Móvil", "Descripción", 1L, null);
+
+    @Test
+    void resumen_cuentaPorEstadoYVencidas() throws TaskValidationException {
+        when(taskRepository.findByProjectId(2L)).thenReturn(List.of(
+                tarea(1L, TaskStatus.TODO, LocalDate.now().minusDays(1)),
+                tarea(2L, TaskStatus.IN_PROGRESS, null),
+                tarea(3L, TaskStatus.IN_PROGRESS, null),
+                tarea(4L, TaskStatus.DONE, LocalDate.now().minusDays(1))));
+
+        assertEquals(new ProjectSummaryResponse(2L, "App Móvil", 4,
+                Map.of("TODO", 1L, "IN_PROGRESS", 2L, "DONE", 1L), 1),
+                service.resumen(proyecto));
+    }
+
+    @Test
+    void resumen_proyectoSinTareas_devuelveCerosEnTodosLosEstados() {
+        when(taskRepository.findByProjectId(2L)).thenReturn(List.of());
+
+        assertEquals(new ProjectSummaryResponse(2L, "App Móvil", 0,
+                Map.of("TODO", 0L, "IN_PROGRESS", 0L, "DONE", 0L), 0),
+                service.resumen(proyecto));
+    }
+
+    private Task tarea(Long id, TaskStatus status, LocalDate dueDate) throws TaskValidationException {
+        return new Task(id, "Tarea " + id, "Descripción", status, Priority.MED, 2L, 1L, dueDate);
+    }
+}


[cost: 0% used · $0.30 left]
```

</details>


---

<sub>5s</sub>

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


[cost: 0% used · $0.30 left]
````

</details>


---

<sub>9s</sub>

### Copilot

El diff parece alinearse con el contrato; ahora verificaré la implementación y las convenciones del contexto actual, incluida seguridad y cobertura de los casos exigidos.

---

<sub>9s</sub>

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

<sub>9s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\main\\java\\com\\taskflow\\dto\\ProjectSummaryResponse.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\dto\ProjectSummaryResponse.java`

<details>
<summary>11 lines</summary>

```
package com.taskflow.dto;

import java.util.Map;

public record ProjectSummaryResponse(
        Long projectId,
        String projectName,
        long totalTasks,
        Map<String, Long> byStatus,
        long overdue
) {
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>9s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\main\\java\\com\\taskflow\\mapper\\ProjectMapper.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\mapper\ProjectMapper.java`

<details>
<summary>34 lines</summary>

```
package com.taskflow.mapper;

import com.taskflow.dto.ProjectSummaryResponse;
import com.taskflow.dto.ProjectResponse;
import com.taskflow.model.Project;
import com.taskflow.model.TaskStatus;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * ProjectMapper — puente DTO &lt;-&gt; dominio del lado Project. Estático, a mano, sin MapStruct.
 *
 * Mapeo trivial: la entidad guarda 'ownerId' directo (no un objeto User), así que aResponse no
 * deriva el id desde un objeto — lee p.getOwnerId() tal cual. Cuando el
 * dominio coincide con el contrato de salida (ProjectResponse con ownerId Long), el mapeo es una línea.
 */
public final class ProjectMapper {

    private ProjectMapper() {
        // no instanciable
    }

    /** Entidad -> DTO de salida. ownerId sale directo del campo (sin puente por objeto). */
    public static ProjectResponse aResponse(Project p) {
        return new ProjectResponse(p.getId(), p.getName(), p.getDescription(),
                p.getOwnerId(), p.getCreatedAt());
    }

    /** Conteos calculados -> DTO de salida del resumen del proyecto. */
    public static ProjectSummaryResponse aResumen(Long projectId, String projectName, long totalTasks,
                                                   Map<TaskStatus, Long> byStatus, long overdue) {
        Map<String, Long> estados = new LinkedHashMap<>();
        for (TaskStatus status : TaskStatus.values()) {
            estados.put(status.name(), byStatus.get(status));
        }
        return new ProjectSummaryResponse(projectId, projectName, totalTasks, estados, overdue);
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>9s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\main\\java\\com\\taskflow\\service\\ProjectService.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\service\ProjectService.java`

<details>
<summary>113 lines</summary>

```
package com.taskflow.service;

import com.taskflow.dto.ProjectRequest;
import com.taskflow.dto.ProjectSummaryResponse;
import com.taskflow.exception.ProjectNotFoundException;
import com.taskflow.mapper.ProjectMapper;
import com.taskflow.model.Project;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.model.User;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * ProjectService — la capa de negocio del lado Project. Cero HTTP aquí (el "no existe" se traduce con
 * orElseThrow -> ProjectNotFoundException; el advice le pone el 404).
 *
 * Dos decisiones que se ven aquí:
 *   - Project guarda un ownerId (Long), no un objeto User, así que 'crear' y 'reemplazar' manejan
 *     ese Long. 'crear' construye con id null y la BD asigna el id (IDENTITY).
 *   - 'tareasDe' usa la derived query taskRepository.findByProjectId(id) en vez de filtrar findAll()
 *     con un stream: el filtro lo hace la BD.
 */
@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;   // para resolver el owner desde el username del JWT

    public ProjectService(ProjectRepository projectRepository, TaskRepository taskRepository,
                          UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    /** Todos los proyectos. */
    public List<Project> listar() {
        return projectRepository.findAll();
    }

    /** Un proyecto por id (el Optional sube tal cual: el controller decide 404 vs 200). */
    public Optional<Project> buscarPorId(Long id) {
        return projectRepository.findById(id);
    }

    /**
     * Las tareas de un proyecto, con la derived query taskRepository.findByProjectId(projectId):
     * el WHERE project_id = ? lo hace
     * la BD (viajan solo las filas del proyecto). "no existe el proyecto" (404) lo decide el
     * controller con buscarPorId; ESTE método, si el proyecto existe pero no tiene tareas, devuelve
     * [] (-> 200 con []). No son lo mismo.
     */
    public List<Task> tareasDe(Long projectId) {
        return taskRepository.findByProjectId(projectId);
    }

    /** Resume las tareas del proyecto por estado y cuenta las vencidas según la regla del dominio. */
    public ProjectSummaryResponse resumen(Project proyecto) {
        List<Task> tareas = taskRepository.findByProjectId(proyecto.getId());
        Map<TaskStatus, Long> porEstado = new EnumMap<>(TaskStatus.class);
        for (TaskStatus status : TaskStatus.values()) {
            porEstado.put(status, 0L);
        }
        long vencidas = 0;
        for (Task tarea : tareas) {
            porEstado.compute(tarea.getStatus(), (status, total) -> total + 1);
            if (tarea.estaVencida()) {
                vencidas++;
            }
        }
        return ProjectMapper.aResumen(proyecto.getId(), proyecto.getName(), tareas.size(), porEstado, vencidas);
    }

    /**
     * Crea un proyecto (POST): el request trae name y description; el ownerId NO es una constante
     * — se resuelve del USERNAME AUTENTICADO (el que puso el JWT en el
     * Authentication). El dueño no lo decide el cliente ni una semilla: es QUIEN llama. createdAt = hoy;
     * id == null -> la BD lo asigna (IDENTITY).
     */
    public Project crear(ProjectRequest request, String ownerUsername) {
        User owner = userRepository.findByUsername(ownerUsername)
                .orElseThrow(() -> new UsernameNotFoundException(ownerUsername));
        Project nuevo = new Project(null, request.name(), request.description(),
                owner.getId(), LocalDate.now());
        return projectRepository.save(nuevo);
    }

    /**
     * Reemplazo COMPLETO (PUT): existe -> reconstruye con el MISMO id, conservando ownerId y createdAt
     * (el cliente no los toca); name y description vienen del request. save con id presente = update.
     * No existe -> 404.
     */
    public Project reemplazar(Long id, ProjectRequest request) {
        Project actual = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        Project reemplazo = new Project(actual.getId(), request.name(), request.description(),
                actual.getOwnerId(), actual.getCreatedAt());
        return projectRepository.save(reemplazo);
    }

    /**
     * Elimina un proyecto (DELETE) con CASCADA MANUAL: borra primero sus tareas (regla "no Task sin
     * Project" — y además la FK task.project_id lo EXIGE: borrar el proyecto con tareas colgando daría
     * una violación de integridad) y luego el proyecto. No existe -> 404. La regla owner/ADMIN no
     * vive aquí: la aplica el @PreAuthorize del controller antes de llegar a este método.
     */
    public void eliminar(Long id) {
        projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        tareasDe(id).forEach(t -> taskRepository.deleteById(t.getId()));   // cascada manual (la FK obliga el orden)
        projectRepository.deleteById(id);
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>9s</sub>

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

<sub>9s</sub>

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

<sub>9s</sub>

### `rg`

**estaVencida|enum TaskStatus|SecurityFilterChain|anyRequest|authenticated|ProjectNotFoundException**

`"estaVencida|enum TaskStatus|SecurityFilterChain|anyRequest|authenticated|ProjectNotFoundException" (src\main\java\com\taskflow)`

<details>
<summary>45 matches</summary>

```
[grep content: 35 matches across 11 file(s) under C:/Users/gusta/taskflow-copilot-gustavo/src/main/java/com/taskflow; delimited groups]

advice/GlobalExceptionHandler.java (2 match(es)):
  4: import com.taskflow.exception.ProjectNotFoundException;
  45:     @ExceptionHandler({TaskNotFoundException.class, ProjectNotFoundException.class})

config/SecurityConfig.java (10 match(es)):
  24: import org.springframework.security.web.SecurityFilterChain;
  30:  *   - la SecurityFilterChain por defecto -> nuestra chain con lambda DSL (moderna: el
  50:      * La SecurityFilterChain. ORDEN de los matchers: de lo específico a lo general, y
  51:      * anyRequest().authenticated() SIEMPRE al final (declararlo antes de un permitAll ->
  55:     public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
  64:                 // anyRequest().authenticated() -> 401, y el navegador cancela la peticion real.
  79:                         // en src/main/resources/static/. Sin esta línea, anyRequest()
  80:                         // .authenticated() devuelve 401 hasta para "/" y el navegador no
  90:                         // heredaría anyRequest().authenticated() -> 401 sin token, y el smoke test
  96:                         .anyRequest().authenticated())

controller/TaskController.java (3 match(es)):
  6: import com.taskflow.exception.ProjectNotFoundException;
  104:      * Validation (400 si falla). Cableo: si el proyecto no existe -> 404 (ProjectNotFoundException).
  113:                 .orElseThrow(() -> new ProjectNotFoundException(projectId));

controller/ProjectController.java (4 match(es)):
  7: import com.taskflow.exception.ProjectNotFoundException;
  66:                 .orElseThrow(() -> new ProjectNotFoundException(id));
  76:                 .orElseThrow(() -> new ProjectNotFoundException(id));
  92:                 .orElseThrow(() -> new ProjectNotFoundException(id));

service/ProjectService.java (5 match(es)):
  5: import com.taskflow.exception.ProjectNotFoundException;
  25:  * orElseThrow -> ProjectNotFoundException; el advice le pone el 404).
  78:             if (tarea.estaVencida()) {
  106:                 .orElseThrow(() -> new ProjectNotFoundException(id));
  120:                 .orElseThrow(() -> new ProjectNotFoundException(id));

controller/InfoController.java:22:  * anyRequest().authenticated() y responde 401 sin token — el curl del deploy fallaría. El test de

model/TaskStatus.java:9: public enum TaskStatus {

model/Task.java (2 match(es)):
  152:     public boolean estaVencida() {
  261:                 + (estaVencida() ? " *VENCIDA*" : "")

service/TaskOrders.java (3 match(es)):
  39:      *   1) las VENCIDAS primero (estaVencida() == true antes que false),
  44:      * reverseOrder() deja HIGH primero. Y reverseOrder() sobre el boolean de estaVencida() deja
  48:             Comparator.comparing(Task::estaVencida, Comparator.reverseOrder())

service/TaskService.java:110:                 .filter(Task::estaVencida)

exception/ProjectNotFoundException.java (3 match(es)):
  4:  * ProjectNotFoundException — se lanza cuando se busca un proyecto por id y NO existe. El
  12: public class ProjectNotFoundException extends RuntimeException {
  16:     public ProjectNotFoundException(Long id) {

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>9s</sub>

### `glob`

**src/test/java/com/taskflow/\*\*/\*Project\*Test.java**

`"src/test/java/com/taskflow/**/*Project*Test.java"`

```
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\unit\ProjectSummaryServiceTest.java
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\slice\ProjectControllerTest.java

[cost: 1% used · $0.30 left]
```


---

<sub>16s</sub>

### Copilot

La lógica central reutiliza `Task.estaVencida()` y los archivos añadidos parecen ser los esperados; confirmaré la protección HTTP efectiva y los detalles de dominio antes de cerrar los hallazgos de cobertura.

---

<sub>16s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\main\\java\\com\\taskflow\\config\\SecurityConfig.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\config\SecurityConfig.java (lines 48-102)`

<details>
<summary>55 lines</summary>

```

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

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>16s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\main\\java\\com\\taskflow\\model\\Task.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\model\Task.java (lines 120-172)`

<details>
<summary>46 lines</summary>

```
        if (projectId == null) {
            throw new TaskValidationException(
                    "Una tarea no puede existir sin proyecto (projectId == null).");
        }
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.projectId = projectId;
        this.assigneeId = assigneeId;
        this.dueDate = dueDate;
    }

    /**
     * Factory de CREACIÓN de negocio: añade la regla temporal (dueDate no en el pasado) y delega en
     * el constructor. id nace null, status nace TODO. La usan el mapper y el servicio tal cual: que
     * Task sea @Entity no cambia esta firma.
     */
    public static Task crear(String title, String description, Priority priority,
                             LocalDate dueDate, Long projectId, Long assigneeId)
            throws TaskValidationException {
        if (dueDate != null && dueDate.isBefore(LocalDate.now())) {
            throw new TaskValidationException(
                    "La fecha límite no puede estar en el pasado: " + dueDate + ".");
        }
        return new Task(null, title, description, TaskStatus.TODO, priority, projectId, assigneeId, dueDate);
    }

    // ---- Comportamiento: vive CON los datos ----

    /** true si tiene fecha, ya pasó, y la tarea aún no está terminada. */
    public boolean estaVencida() {
        return dueDate != null && dueDate.isBefore(LocalDate.now()) && status != TaskStatus.DONE;
    }

    // ---- Getters ----

    public Long getId() {
        return id;
    }

    /** Uso interno (JPA/repo) para el id autoincremental. Nadie más lo llama a mano. */
    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>16s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\main\\java\\com\\taskflow\\model\\TaskStatus.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\model\TaskStatus.java`

<details>
<summary>20 lines</summary>

```
package com.taskflow.model;

/**
 * TaskStatus — los 3 estados posibles de una tarea. Conjunto CERRADO que vigila el
 * compilador: nadie puede meter un "DONEE", como pasaría con String mágicos.
 *
 * Cada constante lleva su 'etiqueta' legible: un enum PUEDE tener campos y constructor.
 */
public enum TaskStatus {
    TODO("Por hacer"),
    IN_PROGRESS("En curso"),
    DONE("Hecha");

    private final String etiqueta;

    TaskStatus(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>16s</sub>

### `view` — Failed

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\main\\java\\com\\taskflow\\exception\\GlobalExceptionHandler.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\exception\GlobalExceptionHandler.java (lines 36-56)`

```
Path does not exist
```


---

<sub>16s</sub>

### `rg`

**getResumen|ProjectSummaryResponse|resumen\\(|aResumen|@AutoConfigureMockMvc|unauth|sinToken|401**

`"getResumen|ProjectSummaryResponse|resumen\(|aResumen|@AutoConfigureMockMvc|unauth|sinToken|401" (src\main\java\com\taskflow\controller\ProjectController.java, src\main\java\com\taskflow\service\ProjectService.java, src\main\java\com\taskflow\mapper\ProjectMapper.java, src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java, src\test\java\com\taskflow\unit\ProjectSummaryServiceTest.java)`

<details>
<summary>27 matches</summary>

```
[grep content: 20 matches across 5 file(s) under C:/Users/gusta/taskflow-copilot-gustavo/src; delimited groups]

test/java/com/taskflow/unit/ProjectSummaryServiceTest.java (5 match(es)):
  3: import com.taskflow.dto.ProjectSummaryResponse;
  51:         assertEquals(new ProjectSummaryResponse(2L, "App Móvil", 4,
  53:                 service.resumen(proyecto));
  60:         assertEquals(new ProjectSummaryResponse(2L, "App Móvil", 0,
  62:                 service.resumen(proyecto));

test/java/com/taskflow/slice/ProjectSummaryControllerTest.java (5 match(es)):
  4: import com.taskflow.dto.ProjectSummaryResponse;
  25: @AutoConfigureMockMvc(addFilters = false)
  38:     void getResumen_proyectoExistente_devuelve200ConCadaCampo() throws Exception {
  41:         when(projectService.resumen(any(Project.class))).thenReturn(new ProjectSummaryResponse(
  56:     void getResumen_proyectoInexistente_devuelve404() throws Exception {

main/java/com/taskflow/mapper/ProjectMapper.java (3 match(es)):
  3: import com.taskflow.dto.ProjectSummaryResponse;
  31:     public static ProjectSummaryResponse aResumen(Long projectId, String projectName, long totalTasks,
  37:         return new ProjectSummaryResponse(projectId, projectName, totalTasks, estados, overdue);

main/java/com/taskflow/service/ProjectService.java (3 match(es)):
  4: import com.taskflow.dto.ProjectSummaryResponse;
  69:     public ProjectSummaryResponse resumen(Project proyecto) {
  82:         return ProjectMapper.aResumen(proyecto.getId(), proyecto.getName(), tareas.size(), porEstado, vencidas);

main/java/com/taskflow/controller/ProjectController.java (4 match(es)):
  5: import com.taskflow.dto.ProjectSummaryResponse;
  74:     public ProjectSummaryResponse getResumen(@PathVariable("id") Long id) {
  77:         return projectService.resumen(proyecto);
  134:      * es owner -> 403 (la API SÍ sabe quién es, por eso 403 y no 401). Proyecto inexistente ->

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>27s</sub>

### Copilot

| # | Gravedad | Archivo:línea | Punto de la checklist | Qué pasa | Qué harías |
|---|---|---|---|---|---|
| 1 | Sugerencia | `src/test/java/com/taskflow/slice/ProjectSummaryControllerTest.java:25` | Tests que prueban algo | El slice desactiva los filtros, así que no comprueba el 401 sin token ni que un usuario autenticado pueda consultar un proyecto ajeno. La configuración actual exige autenticación para esta ruta y no limita el acceso por dueño. | Añadir cobertura de esos dos casos de seguridad. |

**Casos sin test:** petición sin token (401); usuario autenticado que consulta un proyecto que no es suyo. Los demás casos especificados sí tienen cobertura: tareas en los tres estados con vencimiento, proyecto sin tareas, respuesta 200 y proyecto inexistente con 404.

Veredicto: APROBADO

---

<sub>Generated by [GitHub Copilot CLI](https://github.com/features/copilot/cli)</sub>
