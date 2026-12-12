package com.scrumify.scrumify.application.retrospective.command.removeactionitem;

import java.util.UUID;

public record RemoveActionItemCommand(
        UUID projectId,
        UUID sprintId,
        UUID actionItemId) {
}
