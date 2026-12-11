package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.dailycheckin.repository.DailyCheckinRepository;
import com.scrumify.scrumify.domain.entity.dailycheckin.DailyCheckin;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaDailyCheckinRepository;

@Repository
public class DailyCheckinRepositoryImpl implements DailyCheckinRepository {
    private final JpaDailyCheckinRepository jpaDailyCheckinRepository;

    public DailyCheckinRepositoryImpl(JpaDailyCheckinRepository jpaDailyCheckinRepository) {
        this.jpaDailyCheckinRepository = jpaDailyCheckinRepository;
    }

    @Override
    public DailyCheckin save(DailyCheckin dailyCheckin) {
        return jpaDailyCheckinRepository.save(dailyCheckin);
    }

    @Override
    public Optional<DailyCheckin> findByUserIdAndSprintIdAndCheckinDate(
            UUID userId, UUID sprintId, LocalDate checkinDate) {
        return jpaDailyCheckinRepository.findByUserIdAndSprintIdAndCheckinDate(
                userId, sprintId, checkinDate);
    }

    @Override
    public boolean existsByUserIdAndSprintIdAndCheckinDate(
            UUID userId, UUID sprintId, LocalDate checkinDate) {
        return jpaDailyCheckinRepository.existsByUserIdAndSprintIdAndCheckinDate(
                userId, sprintId, checkinDate);
    }
}
