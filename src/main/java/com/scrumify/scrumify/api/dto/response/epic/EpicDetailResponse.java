package com.scrumify.scrumify.api.dto.response.epic;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record EpicDetailResponse(
        UUID id,
        UUID projectId,
        String code,
        String name,
        String description,
        List<EpicBacklogItem> backlogItems,
        EpicResponse.UserSummary createdBy,
        Instant createdAt,
        Instant updatedAt,
        Instant archivedAt) {

    public record EpicBacklogItem(
            UUID id,
            String title,
            String status,
            String code,
            Integer storyPoint) {
    }
}
