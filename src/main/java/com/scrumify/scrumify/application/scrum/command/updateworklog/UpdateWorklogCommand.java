package com.scrumify.scrumify.application.scrum.command.updateworklog;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateWorklogCommand(
        UUID worklogId,
        boolean assigneeIdPresent,
        UUID assigneeId,
        boolean timeHoursPresent,
        BigDecimal timeHours,
        boolean descriptionPresent,
        String description) {
}
