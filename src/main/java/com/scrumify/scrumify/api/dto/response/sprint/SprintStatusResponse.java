package com.scrumify.scrumify.api.dto.response.sprint;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.api.dto.response.pbi.PbiResponse;

public record SprintStatusResponse(
        UUID id,
        UUID projectId,
        String code,
        String name,
        String goal,
        String status,
        LocalDate startDate,
        LocalDate endDate,
        Instant completedAt,
        List<PbiResponse> donePbis,
        List<PbiResponse> unfinishedPbis,
        SprintResponse.UserSummary createdBy,
        Instant createdAt,
        Instant updatedAt) {
}
