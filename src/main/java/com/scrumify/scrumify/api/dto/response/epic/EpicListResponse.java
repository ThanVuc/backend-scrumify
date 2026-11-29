package com.scrumify.scrumify.api.dto.response.epic;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record EpicListResponse(
        List<EpicListItem> items,
        EpicStatistic statistic) {

    public record EpicListItem(
            UUID id,
            UUID projectId,
            String code,
            String name,
            String description,
            EpicItemStatistic statistic,
            EpicResponse.UserSummary createdBy,
            Instant createdAt,
            Instant updatedAt,
            Instant archivedAt) {
    }

    public record EpicItemStatistic(
            int completionCount,
            int inProgressCount,
            int completionPercentage) {
    }

    public record EpicStatistic(
            int totalEpics,
            int totalPBIs,
            int overallCompletion) {
    }
}
