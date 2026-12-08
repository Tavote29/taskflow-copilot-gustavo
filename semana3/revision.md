# Copilot CLI Session

> [!NOTE]
> - **Session ID:** `17654900-fc51-4d3f-95cd-a5698f80fe0b`  
> - **Started:** 8/12/2026, 4:41:25 p.m.  
> - **Duration:** 30s  
> - **Exported:** 8/12/2026, 4:41:55 p.m.  

---

<sub>2s</sub>

### Warning

MCP servers: 2 still pending (taskflow, playwright). Open /mcp for details.

---

<sub>2s</sub>

### User

Revisa semana3/proyecto-final.diff contra la especificación specs/progress.md.

---

<sub>4s</sub>

### `skill`

**verificar-taskflow**

<details>
<summary>Arguments</summary>

```json
{
  "skill": "verificar-taskflow"
}
```

</details>

```
Skill "verificar-taskflow" loaded successfully. Follow the instructions in the skill context.

[cost: 0% used · $0.30 left]
```


---

<sub>5s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\semana3\\proyecto-final.diff.**

`C:\Users\gusta\taskflow-copilot-gustavo\semana3\proyecto-final.diff`

<details>
<summary>261 lines</summary>

```diff
diff --git a/src/main/java/com/taskflow/controller/ReportController.java b/src/main/java/com/taskflow/controller/ReportController.java
new file mode 100644
index 0000000..f5c7170
--- /dev/null
+++ b/src/main/java/com/taskflow/controller/ReportController.java
@@ -0,0 +1,30 @@
+package com.taskflow.controller;
+
+import com.taskflow.dto.ProjectProgressResponse;
+import com.taskflow.service.ProjectService;
+import io.swagger.v3.oas.annotations.Operation;
+import io.swagger.v3.oas.annotations.tags.Tag;
+import org.springframework.web.bind.annotation.GetMapping;
+import org.springframework.web.bind.annotation.RestController;
+
+import java.util.List;
+
+/** Endpoints HTTP de reportes. */
+@RestController
+@Tag(name = "Reports", description = "Reportes de avance de proyectos.")
+public class ReportController {
+
+    private final ProjectService projectService;
+
+    public ReportController(ProjectService projectService) {
+        this.projectService = projectService;
+    }
+
+    /** GET /reports/progress — avance de todos los proyectos. */
+    @Operation(summary = "Consulta el avance de los proyectos",
+            description = "Devuelve el total y las tareas terminadas de cada proyecto, con su porcentaje de avance.")
+    @GetMapping("/reports/progress")
+    public List<ProjectProgressResponse> getProgreso() {
+        return projectService.progresoPorProyecto();
+    }
+}
diff --git a/src/main/java/com/taskflow/dto/ProjectProgressResponse.java b/src/main/java/com/taskflow/dto/ProjectProgressResponse.java
new file mode 100644
index 0000000..bf428a4
--- /dev/null
+++ b/src/main/java/com/taskflow/dto/ProjectProgressResponse.java
@@ -0,0 +1,19 @@
+package com.taskflow.dto;
+
+/**
+ * Respuesta de avance de un proyecto en el reporte global de progreso.
+ *
+ * @param projectId identificador del proyecto
+ * @param projectName nombre del proyecto
+ * @param totalTasks total de tareas del proyecto
+ * @param doneTasks tareas terminadas del proyecto
+ * @param percentDone porcentaje de tareas terminadas, redondeado a un decimal
+ */
+public record ProjectProgressResponse(
+        Long projectId,
+        String projectName,
+        long totalTasks,
+        long doneTasks,
+        double percentDone
+) {
+}
diff --git a/src/main/java/com/taskflow/mapper/ProjectMapper.java b/src/main/java/com/taskflow/mapper/ProjectMapper.java
index cd23dcf..a79f7f2 100644
--- a/src/main/java/com/taskflow/mapper/ProjectMapper.java
+++ b/src/main/java/com/taskflow/mapper/ProjectMapper.java
@@ -2,6 +2,7 @@ package com.taskflow.mapper;
 
 import com.taskflow.dto.ProjectSummaryResponse;
 import com.taskflow.dto.ProjectResponse;
+import com.taskflow.dto.ProjectProgressResponse;
 import com.taskflow.model.Project;
 import com.taskflow.model.TaskStatus;
 
@@ -36,4 +37,11 @@ public final class ProjectMapper {
         }
         return new ProjectSummaryResponse(projectId, projectName, totalTasks, estados, overdue);
     }
+
+    /** Conteos calculados -> DTO de salida del reporte de progreso del proyecto. */
+    public static ProjectProgressResponse aProgreso(Project proyecto, long totalTasks, long doneTasks,
+                                                     double percentDone) {
+        return new ProjectProgressResponse(proyecto.getId(), proyecto.getName(),
+                totalTasks, doneTasks, percentDone);
+    }
 }
diff --git a/src/main/java/com/taskflow/service/ProjectService.java b/src/main/java/com/taskflow/service/ProjectService.java
index 62b418f..b10f0ea 100644
--- a/src/main/java/com/taskflow/service/ProjectService.java
+++ b/src/main/java/com/taskflow/service/ProjectService.java
@@ -1,6 +1,7 @@
 package com.taskflow.service;
 
 import com.taskflow.dto.ProjectRequest;
+import com.taskflow.dto.ProjectProgressResponse;
 import com.taskflow.dto.ProjectSummaryResponse;
 import com.taskflow.exception.ProjectNotFoundException;
 import com.taskflow.mapper.ProjectMapper;
@@ -15,6 +16,7 @@ import org.springframework.security.core.userdetails.UsernameNotFoundException;
 import org.springframework.stereotype.Service;
 
 import java.time.LocalDate;
+import java.util.Comparator;
 import java.util.EnumMap;
 import java.util.List;
 import java.util.Map;
@@ -82,6 +84,24 @@ public class ProjectService {
         return ProjectMapper.aResumen(proyecto.getId(), proyecto.getName(), tareas.size(), porEstado, vencidas);
     }
 
+    /** Avance de todos los proyectos, ordenado por id ascendente. */
+    public List<ProjectProgressResponse> progresoPorProyecto() {
+        return projectRepository.findAll().stream()
+                .sorted(Comparator.comparing(Project::getId))
+                .map(proyecto -> {
+                    List<Task> tareas = taskRepository.findByProjectId(proyecto.getId());
+                    long totalTasks = tareas.size();
+                    long doneTasks = tareas.stream()
+                            .filter(tarea -> tarea.getStatus() == TaskStatus.DONE)
+                            .count();
+                    double percentDone = totalTasks == 0
+                            ? 0.0
+                            : Math.round(doneTasks * 100.0 / totalTasks * 10.0) / 10.0;
+                    return ProjectMapper.aProgreso(proyecto, totalTasks, doneTasks, percentDone);
+                })
+                .toList();
+    }
+
     /**
      * Crea un proyecto (POST): el request trae name y description; el ownerId NO es una constante
      * — se resuelve del USERNAME AUTENTICADO (el que puso el JWT en el
diff --git a/src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java b/src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java
new file mode 100644
index 0000000..8afa41d
--- /dev/null
+++ b/src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java
@@ -0,0 +1,54 @@
+package com.taskflow.slice;
+
+import com.taskflow.controller.ReportController;
+import com.taskflow.dto.ProjectProgressResponse;
+import com.taskflow.security.JwtAuthenticationFilter;
+import com.taskflow.service.ProjectService;
+import org.junit.jupiter.api.Test;
+import org.springframework.beans.factory.annotation.Autowired;
+import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
+import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
+import org.springframework.test.context.bean.override.mockito.MockitoBean;
+import org.springframework.test.web.servlet.MockMvc;
+
+import java.util.List;
+
+import static org.mockito.Mockito.when;
+import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
+
+/** Slice web de GET /reports/progress; la lógica de conteo se prueba en el unit. */
+@WebMvcTest(ReportController.class)
+@AutoConfigureMockMvc(addFilters = false)
+class ProgresoProyectosControllerTest {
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
+    void getProgreso_devuelve200ConCadaCampo() throws Exception {
+        when(projectService.progresoPorProyecto()).thenReturn(List.of(
+                new ProjectProgressResponse(1L, "Plataforma TaskFlow", 5, 1, 20.0),
+                new ProjectProgressResponse(2L, "App Móvil", 3, 1, 33.3)));
+
+        mockMvc.perform(get("/reports/progress"))
+                .andExpect(status().isOk())
+                .andExpect(jsonPath("$[0].projectId").value(1))
+                .andExpect(jsonPath("$[0].projectName").value("Plataforma TaskFlow"))
+                .andExpect(jsonPath("$[0].totalTasks").value(5))
+                .andExpect(jsonPath("$[0].doneTasks").value(1))
+                .andExpect(jsonPath("$[0].percentDone").value(20.0))
+                .andExpect(jsonPath("$[1].projectId").value(2))
+                .andExpect(jsonPath("$[1].projectName").value("App Móvil"))
+                .andExpect(jsonPath("$[1].totalTasks").value(3))
+                .andExpect(jsonPath("$[1].doneTasks").value(1))
+                .andExpect(jsonPath("$[1].percentDone").value(33.3));
+    }
+}
diff --git a/src/test/java/com/taskflow/unit/ProgresoProyectosServiceTest.java b/src/test/java/com/taskflow/unit/ProgresoProyectosServiceTest.java
new file mode 100644
index 0000000..feb45c5
--- /dev/null
+++ b/src/test/java/com/taskflow/unit/ProgresoProyectosServiceTest.java
@@ -0,0 +1,69 @@
+package com.taskflow.unit;
+
+import com.taskflow.dto.ProjectProgressResponse;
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
+import java.util.List;
+
+import static org.junit.jupiter.api.Assertions.assertEquals;
+import static org.mockito.Mockito.when;
+
+/** Unit de ProjectService.progresoPorProyecto con repositorios mockeados y tareas reales. */
+@ExtendWith(MockitoExtension.class)
+class ProgresoProyectosServiceTest {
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
+    @Test
+    void progresoPorProyecto_cuentaRedondeaYOrdenaProyectos() throws TaskValidationException {
+        Project proyecto3 = new Project(3L, "Migración Legacy", "Descripción", 1L, null);
+        Project proyecto1 = new Project(1L, "Plataforma TaskFlow", "Descripción", 1L, null);
+        Project proyecto2 = new Project(2L, "App Móvil", "Descripción", 1L, null);
+        when(projectRepository.findAll()).thenReturn(List.of(proyecto3, proyecto1, proyecto2));
+        when(taskRepository.findByProjectId(1L)).thenReturn(List.of(
+                tarea(1L, 1L, TaskStatus.DONE),
+                tarea(2L, 1L, TaskStatus.TODO),
+                tarea(3L, 1L, TaskStatus.IN_PROGRESS),
+                tarea(4L, 1L, TaskStatus.TODO),
+                tarea(5L, 1L, TaskStatus.TODO)));
+        when(taskRepository.findByProjectId(2L)).thenReturn(List.of(
+                tarea(6L, 2L, TaskStatus.DONE),
+                tarea(7L, 2L, TaskStatus.TODO),
+                tarea(8L, 2L, TaskStatus.IN_PROGRESS)));
+        when(taskRepository.findByProjectId(3L)).thenReturn(List.of());
+
+        assertEquals(List.of(
+                new ProjectProgressResponse(1L, "Plataforma TaskFlow", 5, 1, 20.0),
+                new ProjectProgressResponse(2L, "App Móvil", 3, 1, 33.3),
+                new ProjectProgressResponse(3L, "Migración Legacy", 0, 0, 0.0)),
+                service.progresoPorProyecto());
+    }
+
+    private Task tarea(Long id, Long projectId, TaskStatus status) throws TaskValidationException {
+        return new Task(id, "Tarea " + id, "Descripción", status, Priority.MED,
+                projectId, 1L, null);
+    }
+}


[cost: 0% used · $0.30 left]
```

</details>


---

<sub>5s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\specs\\progress.md.**

`C:\Users\gusta\taskflow-copilot-gustavo\specs\progress.md`

<details>
<summary>78 lines</summary>

````
# Especificación — `GET /reports/progress`

## Qué

Un reporte con el avance de **cada** proyecto: cuántas tareas tiene, cuántas están terminadas y qué
porcentaje representan. Sirve para una pantalla de «cómo vamos» sin pedir las tareas proyecto por
proyecto.

```
GET /reports/progress
Authorization: Bearer <token>
```

## Respuesta 200

```json
[
  { "projectId": 1, "projectName": "Plataforma TaskFlow", "totalTasks": 5, "doneTasks": 1, "percentDone": 20.0 },
  { "projectId": 2, "projectName": "App Móvil",           "totalTasks": 4, "doneTasks": 1, "percentDone": 25.0 },
  { "projectId": 3, "projectName": "Migración Legacy",    "totalTasks": 0, "doneTasks": 0, "percentDone": 0.0 }
]
```

| Campo | Tipo | Qué es |
|---|---|---|
| `projectId` | número | el `id` del proyecto |
| `projectName` | texto | el `name` del proyecto |
| `totalTasks` | número | cuántas tareas tiene el proyecto |
| `doneTasks` | número | cuántas de esas están en `DONE` |
| `percentDone` | número decimal | `doneTasks` entre `totalTasks`, por 100, redondeado a **un decimal** |

## Reglas

1. Aparecen **todos** los proyectos, también los que no tienen tareas.
2. Proyecto sin tareas: `totalTasks` 0, `doneTasks` 0 y `percentDone` **`0.0`**. Nunca `NaN` ni un
   error por dividir entre cero.
3. El porcentaje se calcula en decimal **antes** de dividir (`doneTasks * 100.0 / totalTasks`) y se
   redondea a un decimal: 1 de 3 → `33.3`; 2 de 3 → `66.7`; 1 de 8 → `12.5`. Es la trampa `long/long`
   que ya documenta `ReportService.porcentajeCompletadas()`: con división entera, 1 de 4 da `0`.
4. Orden: por `projectId` ascendente, aunque el repositorio los devuelva en otro orden.
5. Seguridad: cualquier usuario autenticado puede pedirlo (sin token → `401`). No cambies
   `SecurityConfig`.

## Dónde

- DTO de salida nuevo en `com.taskflow.dto`:
  `public record ProjectProgressResponse(Long projectId, String projectName, long totalTasks, long doneTasks, double percentDone)`,
  con su Javadoc.
- Mapper: método nuevo `public static ProjectProgressResponse aProgreso(Project proyecto, long totalTasks, long doneTasks, double percentDone)`
  en `ProjectMapper`.
- Método nuevo en `ProjectService`: `public List<ProjectProgressResponse> progresoPorProyecto()`.
  `ProjectService` ya tiene los dos repositorios que hacen falta (`projectRepository` y
  `taskRepository`): usa `projectRepository.findAll()` y `taskRepository.findByProjectId(Long)`.
  **No agregues métodos a los repositorios.** La cuenta y el redondeo van aquí, no en el controller.
- Controller **nuevo** `ReportController` en `com.taskflow.controller`, con
  `@Tag(name = "Reports", description = …)`, `@GetMapping("/reports/progress")` y `@Operation` en
  español. Recibe `ProjectService` por constructor. Es un controller nuevo, así que ningún slice test
  existente lo conoce y no rompe nada.

## Tests que deben existir al terminar

Los dos en **clases nuevas**:

- **Unit** `src/test/java/com/taskflow/unit/ProgresoProyectosServiceTest.java`, con `@Mock` de
  `ProjectRepository`, `TaskRepository` y `UserRepository` (los tres del constructor de
  `ProjectService`) e `@InjectMocks ProjectService`. Un caso con tres proyectos que el mock devuelve
  en orden `3, 1, 2`:
  - el 1 con 5 tareas y 1 `DONE` → `20.0`;
  - el 2 con 3 tareas y 1 `DONE` → `33.3` (prueba el redondeo);
  - el 3 sin tareas → `0.0`;
  - y la lista sale en orden `1, 2, 3`.
- **Slice** `src/test/java/com/taskflow/slice/ProgresoProyectosControllerTest.java`, con
  `@WebMvcTest(ReportController.class)`, `@AutoConfigureMockMvc(addFilters = false)` y `@MockitoBean`
  de `ProjectService` y `JwtAuthenticationFilter`. Caso: `200` y cada campo del JSON de los dos
  primeros elementos que devuelve el mock (`$[0].projectId`, `$[0].percentDone`, `$[1].totalTasks`…).

## Resultado esperado con la semilla

Con la app recién arrancada con el perfil `h2` y el token de `ana`:

| Petición | Resultado |
|---|---|
| `GET /reports/progress` | `200` con los tres objetos del ejemplo de arriba, en ese orden |
| `PATCH /tasks/1/status` con `{"status": "DONE"}` y luego `GET /reports/progress` | el proyecto 1 pasa a `doneTasks` 2 y `percentDone` `40.0` (la tarea 1 tiene responsable, así que el PATCH responde 200) |
| `GET /reports/progress` sin token | `401` |

## Restricciones para el agente

- No modifiques, borres ni desactives ningún test existente.
- No toques archivos fuera de `ProjectProgressResponse.java` (nuevo), `ProjectMapper.java`,
  `ProjectService.java`, `ReportController.java` (nuevo) y las dos clases de test nuevas.
- Al terminar, `mvn -q test` tiene que pasar completo.

El pull request del proyecto final lleva además `semana3/`, `.github/skills/verificar-taskflow/casos-progress.ps1`
y una línea nueva en `verificar.ps1`. Esos archivos los agregas tú en el proceso (PF-2 a PF-7 de la guía),
no el agente: no cuentan contra esta restricción.


[cost: 0% used · $0.30 left]
````

</details>


---

<sub>7s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\main\\java\\com\\taskflow\\controller\\ReportController.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\controller\ReportController.java`

<details>
<summary>25 lines</summary>

```
package com.taskflow.controller;

import com.taskflow.dto.ProjectProgressResponse;
import com.taskflow.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Endpoints HTTP de reportes. */
@RestController
@Tag(name = "Reports", description = "Reportes de avance de proyectos.")
public class ReportController {

    private final ProjectService projectService;

    public ReportController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /** GET /reports/progress — avance de todos los proyectos. */
    @Operation(summary = "Consulta el avance de los proyectos",
            description = "Devuelve el total y las tareas terminadas de cada proyecto, con su porcentaje de avance.")
    @GetMapping("/reports/progress")
    public List<ProjectProgressResponse> getProgreso() {
        return projectService.progresoPorProyecto();
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>7s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\main\\java\\com\\taskflow\\dto\\ProjectProgressResponse.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\dto\ProjectProgressResponse.java`

<details>
<summary>19 lines</summary>

```
package com.taskflow.dto;

/**
 * Respuesta de avance de un proyecto en el reporte global de progreso.
 *
 * @param projectId identificador del proyecto
 * @param projectName nombre del proyecto
 * @param totalTasks total de tareas del proyecto
 * @param doneTasks tareas terminadas del proyecto
 * @param percentDone porcentaje de tareas terminadas, redondeado a un decimal
 */
public record ProjectProgressResponse(
        Long projectId,
        String projectName,
        long totalTasks,
        long doneTasks,
        double percentDone
) {
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>7s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\main\\java\\com\\taskflow\\mapper\\ProjectMapper.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\mapper\ProjectMapper.java`

<details>
<summary>41 lines</summary>

```
package com.taskflow.mapper;

import com.taskflow.dto.ProjectSummaryResponse;
import com.taskflow.dto.ProjectResponse;
import com.taskflow.dto.ProjectProgressResponse;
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

    /** Conteos calculados -> DTO de salida del reporte de progreso del proyecto. */
    public static ProjectProgressResponse aProgreso(Project proyecto, long totalTasks, long doneTasks,
                                                     double percentDone) {
        return new ProjectProgressResponse(proyecto.getId(), proyecto.getName(),
                totalTasks, doneTasks, percentDone);
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>7s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\main\\java\\com\\taskflow\\service\\ProjectService.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\service\ProjectService.java`

<details>
<summary>132 lines</summary>

```
package com.taskflow.service;

import com.taskflow.dto.ProjectRequest;
import com.taskflow.dto.ProjectProgressResponse;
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
import java.util.Comparator;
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

    /** Avance de todos los proyectos, ordenado por id ascendente. */
    public List<ProjectProgressResponse> progresoPorProyecto() {
        return projectRepository.findAll().stream()
                .sorted(Comparator.comparing(Project::getId))
                .map(proyecto -> {
                    List<Task> tareas = taskRepository.findByProjectId(proyecto.getId());
                    long totalTasks = tareas.size();
                    long doneTasks = tareas.stream()
                            .filter(tarea -> tarea.getStatus() == TaskStatus.DONE)
                            .count();
                    double percentDone = totalTasks == 0
                            ? 0.0
                            : Math.round(doneTasks * 100.0 / totalTasks * 10.0) / 10.0;
                    return ProjectMapper.aProgreso(proyecto, totalTasks, doneTasks, percentDone);
                })
                .toList();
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

<sub>7s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\test\\java\\com\\taskflow\\slice\\ProgresoProyectosControllerTest.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\slice\ProgresoProyectosControllerTest.java`

<details>
<summary>46 lines</summary>

```
package com.taskflow.slice;

import com.taskflow.controller.ReportController;
import com.taskflow.dto.ProjectProgressResponse;
import com.taskflow.security.JwtAuthenticationFilter;
import com.taskflow.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Slice web de GET /reports/progress; la lógica de conteo se prueba en el unit. */
@WebMvcTest(ReportController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProgresoProyectosControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void getProgreso_devuelve200ConCadaCampo() throws Exception {
        when(projectService.progresoPorProyecto()).thenReturn(List.of(
                new ProjectProgressResponse(1L, "Plataforma TaskFlow", 5, 1, 20.0),
                new ProjectProgressResponse(2L, "App Móvil", 3, 1, 33.3)));

        mockMvc.perform(get("/reports/progress"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(1))
                .andExpect(jsonPath("$[0].projectName").value("Plataforma TaskFlow"))
                .andExpect(jsonPath("$[0].totalTasks").value(5))
                .andExpect(jsonPath("$[0].doneTasks").value(1))
                .andExpect(jsonPath("$[0].percentDone").value(20.0))
                .andExpect(jsonPath("$[1].projectId").value(2))
                .andExpect(jsonPath("$[1].projectName").value("App Móvil"))
                .andExpect(jsonPath("$[1].totalTasks").value(3))
                .andExpect(jsonPath("$[1].doneTasks").value(1))
                .andExpect(jsonPath("$[1].percentDone").value(33.3));
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>7s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\test\\java\\com\\taskflow\\unit\\ProgresoProyectosServiceTest.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\unit\ProgresoProyectosServiceTest.java`

<details>
<summary>59 lines</summary>

```
package com.taskflow.unit;

import com.taskflow.dto.ProjectProgressResponse;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

/** Unit de ProjectService.progresoPorProyecto con repositorios mockeados y tareas reales. */
@ExtendWith(MockitoExtension.class)
class ProgresoProyectosServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectService service;

    @Test
    void progresoPorProyecto_cuentaRedondeaYOrdenaProyectos() throws TaskValidationException {
        Project proyecto3 = new Project(3L, "Migración Legacy", "Descripción", 1L, null);
        Project proyecto1 = new Project(1L, "Plataforma TaskFlow", "Descripción", 1L, null);
        Project proyecto2 = new Project(2L, "App Móvil", "Descripción", 1L, null);
        when(projectRepository.findAll()).thenReturn(List.of(proyecto3, proyecto1, proyecto2));
        when(taskRepository.findByProjectId(1L)).thenReturn(List.of(
                tarea(1L, 1L, TaskStatus.DONE),
                tarea(2L, 1L, TaskStatus.TODO),
                tarea(3L, 1L, TaskStatus.IN_PROGRESS),
                tarea(4L, 1L, TaskStatus.TODO),
                tarea(5L, 1L, TaskStatus.TODO)));
        when(taskRepository.findByProjectId(2L)).thenReturn(List.of(
                tarea(6L, 2L, TaskStatus.DONE),
                tarea(7L, 2L, TaskStatus.TODO),
                tarea(8L, 2L, TaskStatus.IN_PROGRESS)));
        when(taskRepository.findByProjectId(3L)).thenReturn(List.of());

        assertEquals(List.of(
                new ProjectProgressResponse(1L, "Plataforma TaskFlow", 5, 1, 20.0),
                new ProjectProgressResponse(2L, "App Móvil", 3, 1, 33.3),
                new ProjectProgressResponse(3L, "Migración Legacy", 0, 0, 0.0)),
                service.progresoPorProyecto());
    }

    private Task tarea(Long id, Long projectId, TaskStatus status) throws TaskValidationException {
        return new Task(id, "Tarea " + id, "Descripción", status, Priority.MED,
                projectId, 1L, null);
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>11s</sub>

### `rg`

**porcentajeCompletadas|SIN\_ASIGNAR|ES\_PENDIENTE**

`"porcentajeCompletadas|SIN_ASIGNAR|ES_PENDIENTE" (src\main\java)`

<details>
<summary>7 matches</summary>

```
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\service\ReportService.java:42:    public static final Predicate<Task> ES_PENDIENTE = t -> t.getStatus() != TaskStatus.DONE;
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\service\ReportService.java:45:    public static final Predicate<Task> SIN_ASIGNAR = t -> t.getAssigneeId() == null;
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\service\ReportService.java:88:    public double porcentajeCompletadas() {
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\service\ReportService.java:104:                .filter(SIN_ASIGNAR.negate())
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\service\ReportService.java:111:                .filter(SIN_ASIGNAR)
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\service\TaskService.java:118:                .filter(ReportService.SIN_ASIGNAR)

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>11s</sub>

### `rg`

**SecurityFilterChain|requestMatchers|authorizeHttpRequests|reports**

`"SecurityFilterChain|requestMatchers|authorizeHttpRequests|reports" in *.java (src\main\java)`

<details>
<summary>13 matches</summary>

```
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\config\SecurityConfig.java:24:import org.springframework.security.web.SecurityFilterChain;
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\config\SecurityConfig.java:30: *   - la SecurityFilterChain por defecto -> nuestra chain con lambda DSL (moderna: el
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\config\SecurityConfig.java:50:     * La SecurityFilterChain. ORDEN de los matchers: de lo específico a lo general, y
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\config\SecurityConfig.java:55:    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\config\SecurityConfig.java:69:                .authorizeHttpRequests(auth -> auth
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\config\SecurityConfig.java:84:                        .requestMatchers(HttpMethod.GET,
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\config\SecurityConfig.java:87:                        .requestMatchers("/auth/**").permitAll()
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\config\SecurityConfig.java:92:                        .requestMatchers("/info").permitAll()
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\config\SecurityConfig.java:93:                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\config\SecurityConfig.java:94:                        .requestMatchers("/h2-console/**").permitAll()
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\controller\ReportController.java:23:    /** GET /reports/progress — avance de todos los proyectos. */
C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\controller\ReportController.java:26:    @GetMapping("/reports/progress")

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>15s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\main\\java\\com\\taskflow\\config\\SecurityConfig.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\config\SecurityConfig.java (lines 65-105)`

<details>
<summary>42 lines</summary>

```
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

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>15s</sub>

### `view`

**view the file at C:\\Users\\gusta\\taskflow-copilot-gustavo\\src\\main\\java\\com\\taskflow\\service\\ReportService.java.**

`C:\Users\gusta\taskflow-copilot-gustavo\src\main\java\com\taskflow\service\ReportService.java (lines 75-100)`

<details>
<summary>24 lines</summary>

```

    /**
     * Buscar por título: las tareas cuyo título CONTIENE q, sin distinguir mayúsculas.
     * derived: el LIKE lo hace la BD (findByTitleContainingIgnoreCase); viajan menos filas que traer todo y filtrar en memoria.
     */
    public List<Task> buscarPorTitulo(String q) {
        return repo.findByTitleContainingIgnoreCase(q);
    }

    /**
     * % completadas: DONE respecto al total.
     * derived: contar en la BD (countByStatus/count), no traer todo para contarlo; ojo con la trampa long/long (* 100.0).
     */
    public double porcentajeCompletadas() {
        long total = repo.count();
        if (total == 0) {
            return 0.0;                                  // evita 0/0 = NaN
        }
        long completadas = repo.countByStatus(TaskStatus.DONE);
        return completadas * 100.0 / total;             // * 100.0 ANTES de dividir (si no, división entera -> 0)
    }

    /**
     * Tareas por asignado: agrupa por assigneeId (primero descarta las sin responsable: groupingBy
     * lanza NPE si el clasificador da null).
     * streams: es otra agrupación Map&lt;K, List&lt;Task&gt;&gt; que GROUP BY no devuelve; claridad a esta escala.

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>25s</sub>

### `rg`

**void getProgreso|void progresoPorProyecto**

`"void getProgreso|void progresoPorProyecto" (src\test\java\com\taskflow\slice\ProgresoProyectosControllerTest.java, src\test\java\com\taskflow\unit\ProgresoProyectosServiceTest.java)`

```
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\slice\ProgresoProyectosControllerTest.java:36:    void getProgreso_devuelve200ConCadaCampo() throws Exception {
C:\Users\gusta\taskflow-copilot-gustavo\src\test\java\com\taskflow\unit\ProgresoProyectosServiceTest.java:41:    void progresoPorProyecto_cuentaRedondeaYOrdenaProyectos() throws TaskValidationException {

[cost: 1% used · $0.30 left]
```


---

<sub>30s</sub>

### Copilot

| # | Gravedad | Archivo:línea | Punto de la checklist | Qué pasa | Qué harías |
|---|---|---|---|---|---|
| 1 | Sugerencia | `ProgresoProyectosControllerTest.java:36` | Tests que prueban algo | El slice valida la respuesta 200 y sus campos, pero no cubre `401` sin token ni el resultado tras cambiar el estado de una tarea en la semilla. La regla de seguridad sí queda protegida por el `anyRequest().authenticated()` existente. | Cubrir esos escenarios en una verificación de integración o smoke test; no hace falta tocar `SecurityConfig`. |

**Casos sin test:** en las clases nuevas no se automatizan la petición sin token ni la secuencia `PATCH /tasks/1/status` seguida de `GET /reports/progress` con la semilla. Los casos unitarios y slice requeridos —conteo, redondeo, proyecto vacío, orden y campos JSON— sí están cubiertos.

Veredicto: APROBADO

---

<sub>Generated by [GitHub Copilot CLI](https://github.com/features/copilot/cli)</sub>
