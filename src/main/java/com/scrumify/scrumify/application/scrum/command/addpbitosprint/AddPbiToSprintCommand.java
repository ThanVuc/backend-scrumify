package com.scrumify.scrumify.application.scrum.command.addpbitosprint;

import java.util.List;
import java.util.UUID;

public record AddPbiToSprintCommand(
        UUID projectId,
        UUID sprintId,
        UUID bodySprintId,
        List<UUID> pbis) {
}
