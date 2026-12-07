package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.scrum.repository.DailyCheckinRepository;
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
    public Optional<DailyCheckin> findByUserIdAndCheckinDate(UUID userId, LocalDate checkinDate) {
        return jpaDailyCheckinRepository.findByUserIdAndCheckinDate(userId, checkinDate);
    }

    @Override
    public boolean existsByUserIdAndCheckinDate(UUID userId, LocalDate checkinDate) {
        return jpaDailyCheckinRepository.existsByUserIdAndCheckinDate(userId, checkinDate);
    }
}
