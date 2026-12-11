package com.scrumify.scrumify.application.dailycheckin.repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.dailycheckin.DailyCheckin;

public interface DailyCheckinRepository {
    DailyCheckin save(DailyCheckin dailyCheckin);

    Optional<DailyCheckin> findByUserIdAndSprintIdAndCheckinDate(
            UUID userId, UUID sprintId, LocalDate checkinDate);

    boolean existsByUserIdAndSprintIdAndCheckinDate(
            UUID userId, UUID sprintId, LocalDate checkinDate);
}
