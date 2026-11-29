package com.scrumify.scrumify.application.scrum.query.detailepic;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.application.scrum.command.createepic.EpicResult;

public record EpicDetailResult(
        UUID id,
        UUID projectId,
        String code,
        String name,
        String description,
        List<EpicBacklogItemResult> backlogItems,
        EpicResult.UserSummaryResult createdBy,
        Instant createdAt,
        Instant updatedAt,
        Instant archivedAt) {

    public record EpicBacklogItemResult(
            UUID id,
            String title,
            String status,
            String code,
            Integer storyPoint) {
    }
}
