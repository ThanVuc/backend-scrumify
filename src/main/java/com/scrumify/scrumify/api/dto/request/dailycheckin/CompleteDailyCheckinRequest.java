package com.scrumify.scrumify.api.dto.request.dailycheckin;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CompleteDailyCheckinRequest(
        List<@Valid @NotNull(message = "Task update item must not be null") TaskUpdateItem> taskUpdates,

        @Pattern(
                regexp = "^(DAY_OFF|MEETINGS|BLOCKED|NO_PROGRESS|OTHER)$",
                message = "noWorklogReason must be DAY_OFF, MEETINGS, BLOCKED, NO_PROGRESS, or OTHER")
        String noWorklogReason,

        String customReason) {

    @AssertTrue(message = "Custom reason is required when noWorklogReason is OTHER")
    public boolean isCustomReasonValid() {
        return !"OTHER".equals(noWorklogReason) || (customReason != null && !customReason.isBlank());
    }

    public record TaskUpdateItem(
            @NotNull(message = "Task ID is required")
            UUID taskId,

            @Pattern(
                    regexp = "^(TODO|INPROGRESS|INREVIEW|DONE)$",
                    message = "Status must be TODO, INPROGRESS, INREVIEW, or DONE")
            String status,

            @DecimalMin(value = "0.0", inclusive = false, message = "Time hours must be greater than 0")
            @Digits(integer = 8, fraction = 2, message = "Time hours must have at most 8 integer digits and 2 fractional digits")
            BigDecimal timeHours,

            LocalDate logDate,

            String description) {

        @AssertTrue(message = "Each task update must provide at least one of status or timeHours")
        public boolean isAtLeastOneUpdateProvided() {
            return status != null || timeHours != null;
        }
    }
}
