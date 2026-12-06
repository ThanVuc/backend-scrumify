package com.scrumify.scrumify.application.scrum.command.createworklog;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateWorklogCommand(
        UUID taskId,
        UUID assigneeId,
        BigDecimal timeHours,
        LocalDate logDate,
        String description) {
}
