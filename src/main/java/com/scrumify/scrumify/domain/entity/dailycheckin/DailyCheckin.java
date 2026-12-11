package com.scrumify.scrumify.domain.entity.dailycheckin;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.github.f4b6a3.uuid.UuidCreator;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;
import com.scrumify.scrumify.domain.entity.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "daily_checkins", uniqueConstraints = @UniqueConstraint(
        name = "uq_daily_checkins_user_id_sprint_id_checkin_date",
        columnNames = {"user_id", "sprint_id", "checkin_date"}))
@Getter
public class DailyCheckin {

    public DailyCheckin() {
        this.id = UuidCreator.getTimeOrderedEpoch(Instant.now());
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @Setter
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sprint_id", nullable = false)
    @Setter
    private Sprint sprint;

    @Column(name = "checkin_date", nullable = false)
    @Setter
    private LocalDate checkinDate;

    @Column(name = "target_date", nullable = false)
    @Setter
    private LocalDate targetDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    @Setter
    private DailyCheckinStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "no_worklog_reason", length = 32)
    @Setter
    private NoWorklogReason noWorklogReason;

    @Column(name = "custom_reason", columnDefinition = "text")
    @Setter
    private String customReason;

    @Column(name = "completed_at", nullable = false)
    @Setter
    private Instant completedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
