package com.scrumify.scrumify.application.scrum.command.createchecklist;

import java.time.Instant;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.checklist.Checklist;

public record ChecklistResult(
        UUID id,
        UUID taskId,
        String name,
        boolean isDone,
        Instant createdAt,
        Instant updatedAt) {

    public static ChecklistResult from(Checklist checklist) {
        return new ChecklistResult(
                checklist.getId(),
                checklist.getTask().getId(),
                checklist.getName(),
                checklist.isDone(),
                checklist.getCreatedAt(),
                checklist.getUpdatedAt());
    }
}
