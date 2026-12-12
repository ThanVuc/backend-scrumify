package com.scrumify.scrumify.application.retrospective.command.createactionitem;

import java.time.LocalDate;
import java.util.UUID;

public record CreateActionItemCommand(
        UUID projectId,
        UUID sprintId,
        UUID itemId,
        String title,
        String description,
        UUID assigneeId,
        LocalDate dueDate) {
}
