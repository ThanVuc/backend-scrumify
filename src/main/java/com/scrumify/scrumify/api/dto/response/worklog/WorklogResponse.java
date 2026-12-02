package com.scrumify.scrumify.api.dto.response.worklog;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record WorklogResponse(
        UUID id,
        UUID taskId,
        UUID assigneeId,
        BigDecimal timeHours,
        String description,
        Instant createdAt,
        Instant updatedAt) {
}
