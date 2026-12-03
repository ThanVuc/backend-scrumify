package com.scrumify.scrumify.application.scrum.query.listsprint;

import java.util.UUID;

public record ListSprintQuery(
        UUID projectId,
        UUID pbiId,
        UUID epicId,
        String search) {
}
