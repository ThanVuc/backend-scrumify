package com.scrumify.scrumify.application.scrum.query.listpbi;

import java.time.Instant;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;

public record PbiResult(
        UUID id,
        String code,
        UUID backlogId,
        UUID epicId,
        EpicSummaryResult epic,
        SprintSummaryResult sprint,
        String title,
        String description,
        String status,
        String priority,
        Integer storyPoints,
        UserSummaryResult createdBy,
        Instant createdAt,
        Instant updatedAt,
        Instant archivedAt,
        boolean isLocked,
        Instant lockedAt) {

    public record EpicSummaryResult(UUID id, String name) {
    }

    public record SprintSummaryResult(UUID id, String name, String status) {
    }

    public record UserSummaryResult(UUID id, String name) {
    }

    public static PbiResult from(Pbi pbi, Sprint sprint) {
        EpicSummaryResult epicSummary = pbi.getEpic() == null
                ? null
                : new EpicSummaryResult(pbi.getEpic().getId(), pbi.getEpic().getName());
        SprintSummaryResult sprintSummary = sprint == null
                ? null
                : new SprintSummaryResult(sprint.getId(), sprint.getName(), sprint.getStatus().name());
        UserSummaryResult createdBySummary = pbi.getCreatedBy() == null
                ? null
                : new UserSummaryResult(pbi.getCreatedBy().getId(), pbi.getCreatedBy().getFullName());
        return new PbiResult(
                pbi.getId(),
                pbi.getCode(),
                pbi.getBacklog().getId(),
                pbi.getEpic() == null ? null : pbi.getEpic().getId(),
                epicSummary,
                sprintSummary,
                pbi.getTitle(),
                pbi.getDescription(),
                pbi.getStatus().name(),
                pbi.getPriority().name(),
                pbi.getStoryPoints(),
                createdBySummary,
                pbi.getCreatedAt(),
                pbi.getUpdatedAt(),
                pbi.getArchivedAt(),
                pbi.isLocked(),
                pbi.getLockedAt());
    }
}
