package com.scrumify.scrumify.application.retrospective.command.removereflectionitem;

import java.util.UUID;

public record RemoveReflectionItemCommand(
        UUID projectId,
        UUID sprintId,
        UUID itemId) {
}
