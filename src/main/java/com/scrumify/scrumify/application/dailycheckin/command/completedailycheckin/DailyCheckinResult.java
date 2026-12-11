package com.scrumify.scrumify.application.dailycheckin.command.completedailycheckin;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.dailycheckin.DailyCheckin;

public record DailyCheckinResult(
        UUID id,
        UUID userId,
        UUID sprintId,
        LocalDate checkinDate,
        LocalDate targetDate,
        String status,
        String noWorklogReason,
        String customReason,
        Instant completedAt,
        Instant createdAt,
        Instant updatedAt) {

    public static DailyCheckinResult from(DailyCheckin checkin) {
        return new DailyCheckinResult(
                checkin.getId(),
                checkin.getUser().getId(),
                checkin.getSprint().getId(),
                checkin.getCheckinDate(),
                checkin.getTargetDate(),
                checkin.getStatus().name(),
                checkin.getNoWorklogReason() == null ? null : checkin.getNoWorklogReason().name(),
                checkin.getCustomReason(),
                checkin.getCompletedAt(),
                checkin.getCreatedAt(),
                checkin.getUpdatedAt());
    }
}
