package com.scrumify.scrumify.application.scrum.repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.dailycheckin.DailyCheckin;

public interface DailyCheckinRepository {
    DailyCheckin save(DailyCheckin dailyCheckin);
    Optional<DailyCheckin> findByUserIdAndCheckinDate(UUID userId, LocalDate checkinDate);
    boolean existsByUserIdAndCheckinDate(UUID userId, LocalDate checkinDate);
}
