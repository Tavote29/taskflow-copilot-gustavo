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
