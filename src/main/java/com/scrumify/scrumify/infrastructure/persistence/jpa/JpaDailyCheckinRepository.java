package com.scrumify.scrumify.infrastructure.persistence.jpa;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.scrumify.scrumify.domain.entity.dailycheckin.DailyCheckin;

public interface JpaDailyCheckinRepository extends JpaRepository<DailyCheckin, UUID> {
    Optional<DailyCheckin> findByUserIdAndCheckinDate(UUID userId, LocalDate checkinDate);
    boolean existsByUserIdAndCheckinDate(UUID userId, LocalDate checkinDate);
}
