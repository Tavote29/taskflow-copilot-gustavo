# Proyecto final · Semana 3 · GitHub Copilot


**Alumno:** `Gustavo Angel Lopez Lopez` · **Usuario de GitHub:** `Tavote29`

## 1. Qué construí


| | Feature | Especificación |
|---|---|---|
| [X] | `GET /reports/progress` — avance por proyecto | [`specs/progress.md`](../specs/progress.md) |

## 2. El pull request

- **URL del PR (mergeado):** `https://github.com/Tavote29/taskflow-copilot-gustavo/pull/5`
- **Commit del merge en `main`:** `17709fa (HEAD -> main, origin/main) Merge pull request #5 from Tavote29/feature/progress`
- **Comentarios de Copilot code review:** `0`

## 3. Cómo lo hice



| Paso | Qué hice | Evidencia |
|---|---|---|
| Rama y spec | `git switch -c feature/progress` y copié la spec a `specs/` | `git log --oneline main..feature/progress` (antes del merge) |
| Implementación | `copilot -p "/crear-endpoint-taskflow …"` con `gpt-6-luna` | `semana3/sesion-implementacion.md` (tiene la línea `Skill "crear-endpoint-taskflow" loaded successfully`) |
| Revisión | agente `revisor` sobre `semana3/proyecto-final.diff` | `semana3/revision.md` (termina con `Veredicto:`) |
| Tests | `mvn test` en verde | `RESULTADO: 12/12 OK` |
| Comprobación REST | `verificar.ps1` con `casos-progress.ps1` | sección 5 de este documento |
| Code review | Copilot en el PR | la pestaña *Files changed* del PR |

## 4. Qué hizo el agente y qué corregí yo

| # | Qué hizo mal el agente (archivo) | Quién lo detectó | Cómo quedó corregido |
|---|---|---|---|


**Lo que el agente hizo bien a la primera** (una o dos líneas): `No tuve que corregir ningun archivo`

## 5. Comprobaciones REST


```text
Repositorio: C:\Users\gusta\taskflow-copilot-gustavo
URL de la app: http://127.0.0.1:8080
Empaquetando con Maven (mvn -q package -DskipTests), tarda unos segundos...
App arrancando (PID 17312). Esperando a que /info responda...
App lista en 5 s.
[OK]    GET /tasks/overdue devuelve solo la tarea 7
[OK]    GET /tasks/unassigned devuelve las tareas 4 y 6
[OK]    GET /projects/1/summary
[OK]    GET /projects/2/summary
[OK]    GET /projects/3/summary
[OK]    GET /projects/99/summary responde 404
[OK]    GET /projects/1/summary sin token responde 401
[OK]    GET /reports/progress devuelve los 3 proyectos con la semilla
[OK]    El proyecto 1 se llama «Plataforma TaskFlow»
[OK]    Tras pasar la tarea 1 a DONE, el proyecto 1 queda en 2/5 = 40
[OK]    GET /reports/progress sin token responde 401
App detenida (PID 17312).
[OK]    App apagada: el puerto 8080 ya no responde
RESULTADO: 12/12 OK
```

## 6. Créditos de la semana


| Qué | AI credits |
|---|---|
| Usados en diciembre según github.com (incluye semanas anteriores si usaste Copilot antes) | `204` |
| Implementación con la skill (`AI Credits` del PF-2) | `0.92` |
| Revisión del `revisor` (`AI Credits` del PF-3) | `0.51` |
| Correcciones del PF-4 y del PF-6, si hubo (`AI Credits`) | `0` |
