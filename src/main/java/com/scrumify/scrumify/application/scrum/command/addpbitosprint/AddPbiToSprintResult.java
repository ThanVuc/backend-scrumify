package com.scrumify.scrumify.application.scrum.command.addpbitosprint;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AddPbiToSprintResult(
        UUID sprintId,
        List<UUID> pbis,
        Instant addedAt) {
}
