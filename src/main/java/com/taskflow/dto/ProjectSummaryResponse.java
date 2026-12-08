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
