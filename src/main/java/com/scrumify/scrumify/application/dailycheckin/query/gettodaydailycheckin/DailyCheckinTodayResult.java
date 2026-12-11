package com.scrumify.scrumify.application.dailycheckin.query.gettodaydailycheckin;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.application.dailycheckin.command.completedailycheckin.DailyCheckinResult;

public record DailyCheckinTodayResult(
        boolean required,
        UUID sprintId,
        LocalDate checkinDate,
        LocalDate targetDate,
        String scenario,
        SummaryResult summary,
        List<TaskItemResult> assignedTasks,
        DailyCheckinResult checkin) {

    public record SummaryResult(
            int assignedTasksCount,
            int loggedTasksCount,
            BigDecimal totalLoggedHours) {
    }

    public record TaskItemResult(
            UUID id,
            UUID projectId,
            String code,
            String title,
            String status,
            BigDecimal loggedHours,
            boolean hasWorklog) {
    }
}
