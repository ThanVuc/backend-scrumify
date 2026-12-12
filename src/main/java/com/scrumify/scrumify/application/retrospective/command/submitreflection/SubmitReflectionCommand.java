package com.scrumify.scrumify.application.retrospective.command.submitreflection;

import java.util.List;
import java.util.UUID;

public record SubmitReflectionCommand(
        UUID projectId,
        UUID sprintId,
        List<String> wentWell,
        List<String> needsImprovement) {
}
