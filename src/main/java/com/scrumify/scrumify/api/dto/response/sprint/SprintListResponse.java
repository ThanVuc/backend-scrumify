package com.scrumify.scrumify.api.dto.response.sprint;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SprintListResponse(
        List<SprintListItem> items,
        SprintStatistic statistic) {

    public record SprintListItem(
            UUID id,
            UUID projectId,
            String code,
            String name,
            String goal,
            String status,
            LocalDate startDate,
            LocalDate endDate,
            Instant completedAt,
            SprintResponse.UserSummary createdBy,
            Instant createdAt,
            Instant updatedAt,
            @JsonProperty("pBIsCount") int pbisCount,
            @JsonProperty("sPCount") int spCount,
            @JsonProperty("resolvedSP") int resolvedSp) {
    }

    public record SprintStatistic(
            int activeVelocity,
            double pace,
            int completedPBIsCount,
            double avgCommitment) {
    }
}
