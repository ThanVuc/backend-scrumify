package com.scrumify.scrumify.api.dto.response.dailycheckin;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record DailyCheckinTodayResponse(
        boolean required,
        UUID sprintId,
        LocalDate checkinDate,
        LocalDate targetDate,
        String scenario,
        Summary summary,
        List<TaskItem> assignedTasks,
        DailyCheckinResponse checkin) {

    public record Summary(
            int assignedTasksCount,
            int loggedTasksCount,
            BigDecimal totalLoggedHours) {
    }

    public record TaskItem(
            UUID id,
            UUID projectId,
            String code,
            String title,
            String status,
            BigDecimal loggedHours,
            boolean hasWorklog) {
    }
}
