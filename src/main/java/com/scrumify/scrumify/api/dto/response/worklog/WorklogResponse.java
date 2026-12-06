package com.scrumify.scrumify.api.dto.response.worklog;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record WorklogResponse(
        UUID id,
        UUID taskId,
        UUID assigneeId,
        BigDecimal timeHours,
        LocalDate logDate,
        String description,
        Instant createdAt,
        Instant updatedAt) {
}
