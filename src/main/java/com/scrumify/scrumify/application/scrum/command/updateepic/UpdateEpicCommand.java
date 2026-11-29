package com.scrumify.scrumify.application.scrum.command.updateepic;

import java.util.List;
import java.util.UUID;

public record UpdateEpicCommand(
        UUID epicId,
        boolean namePresent,
        String name,
        boolean descriptionPresent,
        String description,
        boolean pbisPresent,
        List<UUID> pbis,
        Boolean archived) {
}
