package com.scrumify.scrumify.application.scrum.query.listepic;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.application.scrum.command.createepic.EpicResult;

public record EpicListResult(
        List<EpicListItemResult> items,
        EpicStatisticResult statistic) {

    public record EpicListItemResult(
            UUID id,
            UUID projectId,
            String code,
            String name,
            String description,
            EpicItemStatisticResult statistic,
            EpicResult.UserSummaryResult createdBy,
            Instant createdAt,
            Instant updatedAt,
            Instant archivedAt) {
    }

    public record EpicItemStatisticResult(
            int completionCount,
            int inProgressCount,
            int completionPercentage) {
    }

    public record EpicStatisticResult(
            int totalEpics,
            int totalPBIs,
            int overallCompletion) {
    }
}
