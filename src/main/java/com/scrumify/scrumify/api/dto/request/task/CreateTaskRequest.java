package com.scrumify.scrumify.api.dto.request.task;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 256, message = "Title must not exceed 256 characters")
        String title,

        String description,

        @NotNull(message = "PBI ID is required")
        UUID pbiId,

        Boolean isDebt,

        @Pattern(
                regexp = "^(DEVELOPMENT|BUG_FIX|TESTING|DESIGN|RESEARCH|DOCUMENTATION|DEVOPS|OTHER)$",
                message = "Work type must be DEVELOPMENT, BUG_FIX, TESTING, DESIGN, RESEARCH, DOCUMENTATION, DEVOPS, or OTHER")
        String workType,

        UUID assigneeId,

        LocalDate startDate,

        LocalDate dueDate,

        @NotBlank(message = "Priority is required")
        @Pattern(regexp = "^(LOW|MEDIUM|HIGH|HIGHEST)$", message = "Priority must be LOW, MEDIUM, HIGH, or HIGHEST")
        String priority,

        @DecimalMin(value = "0.00", message = "Estimated time hour must be greater than or equal to 0")
        @Digits(integer = 8, fraction = 2, message = "Estimated time hour must have at most 8 integer digits and 2 fractional digits")
        BigDecimal estimatedTimeHour) {
}
