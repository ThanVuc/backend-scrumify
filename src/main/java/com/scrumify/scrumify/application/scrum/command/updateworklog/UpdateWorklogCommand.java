package com.scrumify.scrumify.application.scrum.command.updateworklog;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record UpdateWorklogCommand(
        UUID worklogId,
        boolean assigneeIdPresent,
        UUID assigneeId,
        boolean timeHoursPresent,
        BigDecimal timeHours,
        boolean logDatePresent,
        LocalDate logDate,
        boolean descriptionPresent,
        String description) {
}
