Añade GET /reports/progress a TaskFlow API para consultar el avance de todos los proyectos, reutilizando las capas de servicio y mapeo existentes.

Cambios:

Calcula totales, tareas terminadas y porcentajes redondeados a un decimal, ordenados por proyecto.
Añade pruebas unitarias, pruebas HTTP y comprobaciones con la aplicación arrancada.
Documenta la especificación y el proceso de implementación y revisión.
Archivo	Descripción
src/​test/​java/​com/​taskflow/​unit/​ProgresoProyectosServiceTest.java	Comprueba conteos, redondeo, orden y proyectos vacíos.
src/​test/​java/​com/​taskflow/​slice/​ProgresoProyectosControllerTest.java	Comprueba respuesta HTTP y campos JSON.
src/​main/​java/​com/​taskflow/​service/​ProjectService.java	Calcula el progreso por proyecto.
src/​main/​java/​com/​taskflow/​mapper/​ProjectMapper.java	Convierte los resultados al DTO.
src/​main/​java/​com/​taskflow/​dto/​ProjectProgressResponse.java	Define el contrato de respuesta.
src/​main/​java/​com/​taskflow/​controller/​ReportController.java	Expone la ruta del reporte.
specs/​progress.md	Define requisitos y resultados esperados.
semana3/​sesion-implementacion.md	Registra la sesión de implementación.
semana3/​revision.md	Registra la revisión previa.
semana3/​proyecto-final.diff	Conserva el diff de implementación.
semana3/​creditos.txt	Registra créditos del proceso.
.github/​skills/​verificar-taskflow/​verificar.ps1	Integra las comprobaciones de progreso.
.github/​skills/​verificar-taskflow/​casos-progress.ps1	Comprueba semilla, actualización y acceso sin token.