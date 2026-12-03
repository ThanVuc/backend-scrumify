package com.scrumify.scrumify.application.scrum.command.updatesprintstatus;

import java.util.UUID;

public record UpdateSprintStatusCommand(
        UUID projectId,
        UUID sprintId,
        SprintStatusAction action) {
}
