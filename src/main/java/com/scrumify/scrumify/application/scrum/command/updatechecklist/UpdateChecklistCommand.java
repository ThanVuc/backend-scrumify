package com.scrumify.scrumify.application.scrum.command.updatechecklist;

import java.util.UUID;

public record UpdateChecklistCommand(
        UUID checklistId,
        boolean namePresent,
        String name,
        boolean isDonePresent,
        Boolean isDone) {
}
