package com.scrumify.scrumify.application.retrospective.command.completeretrospective;

import java.util.UUID;

public record CompleteRetrospectiveCommand(
        UUID projectId,
        UUID sprintId) {
}
