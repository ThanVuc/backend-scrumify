package com.scrumify.scrumify.application.scrum.command.createepic;

import java.time.Instant;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.epic.Epic;

public record EpicResult(
        UUID id,
        UUID projectId,
        String code,
        String name,
        String description,
        UserSummaryResult createdBy,
        Instant createdAt,
        Instant updatedAt,
        Instant archivedAt) {

    public record UserSummaryResult(UUID id, String name) {
    }

    public static EpicResult from(Epic epic) {
        UserSummaryResult createdBy = epic.getCreatedBy() == null
                ? null
                : new UserSummaryResult(epic.getCreatedBy().getId(), epic.getCreatedBy().getFullName());
        return new EpicResult(
                epic.getId(),
                epic.getProject().getId(),
                epic.getCode(),
                epic.getName(),
                epic.getDescription(),
                createdBy,
                epic.getCreatedAt(),
                epic.getUpdatedAt(),
                epic.getArchivedAt());
    }
}
