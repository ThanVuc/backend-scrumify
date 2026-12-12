package com.scrumify.scrumify.api.dto.response.pbi;

import java.time.Instant;
import java.util.UUID;

public record PbiResponse(
        UUID id,
        String code,
        UUID backlogId,
        UUID epicId,
        EpicSummary epic,
        SprintSummary sprint,
        String title,
        String description,
        String status,
        String priority,
        Integer storyPoints,
        UserSummary createdBy,
        Instant createdAt,
        Instant updatedAt,
        Instant archivedAt,
        boolean isLocked,
        Instant lockedAt) {

    public record EpicSummary(UUID id, String name) {
    }

    public record SprintSummary(UUID id, String name, String status) {
    }

    public record UserSummary(UUID id, String name) {
    }
}
