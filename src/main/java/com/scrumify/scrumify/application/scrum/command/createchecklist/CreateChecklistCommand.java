package com.scrumify.scrumify.application.scrum.command.createchecklist;

import java.util.UUID;

public record CreateChecklistCommand(
        UUID taskId,
        String name) {
}
