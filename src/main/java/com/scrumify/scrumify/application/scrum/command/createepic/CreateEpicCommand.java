package com.scrumify.scrumify.application.scrum.command.createepic;

import java.util.UUID;

public record CreateEpicCommand(
        UUID projectId,
        String name,
        String description) {
}
