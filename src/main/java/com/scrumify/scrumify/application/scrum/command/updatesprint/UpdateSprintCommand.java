package com.scrumify.scrumify.application.scrum.command.updatesprint;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateSprintCommand(
        UUID projectId,
        UUID sprintId,
        boolean namePresent,
        String name,
        boolean goalPresent,
        String goal,
        boolean startDatePresent,
        LocalDate startDate,
        boolean endDatePresent,
        LocalDate endDate) {
}
