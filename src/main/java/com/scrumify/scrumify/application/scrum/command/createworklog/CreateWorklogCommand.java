package com.scrumify.scrumify.application.scrum.command.createworklog;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateWorklogCommand(
        UUID taskId,
        UUID assigneeId,
        BigDecimal timeHours,
        String description) {
}
