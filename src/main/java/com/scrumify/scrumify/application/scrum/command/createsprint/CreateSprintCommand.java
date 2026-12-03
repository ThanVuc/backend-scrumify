package com.scrumify.scrumify.application.scrum.command.createsprint;

import java.time.LocalDate;
import java.util.UUID;

public record CreateSprintCommand(
        UUID projectId,
        String name,
        String goal,
        LocalDate startDate,
        LocalDate endDate) {
}
