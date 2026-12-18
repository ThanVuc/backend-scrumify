package com.scrumify.scrumify.domain.entity.statistic;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.github.f4b6a3.uuid.UuidCreator;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "sprint_completion_snapshots")
@Getter
public class SprintCompletionSnapshot {

    public SprintCompletionSnapshot() {
        this.id = UuidCreator.getTimeOrderedEpoch(Instant.now());
        this.createdAt = Instant.now();
    }

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sprint_id", nullable = false, unique = true)
    @Setter
    private Sprint sprint;

    @Column(name = "committed_story_points", nullable = false)
    @Setter
    private int committedStoryPoints;

    @Column(name = "delivered_story_points", nullable = false)
    @Setter
    private int deliveredStoryPoints;

    @Column(name = "committed_pbis_count", nullable = false)
    @Setter
    private int committedPbisCount;

    @Column(name = "completed_pbis_count", nullable = false)
    @Setter
    private int completedPbisCount;

    @Column(name = "total_tasks_count", nullable = false)
    @Setter
    private int totalTasksCount;

    @Column(name = "completed_tasks_count", nullable = false)
    @Setter
    private int completedTasksCount;

    @Column(name = "estimated_hours", nullable = false, precision = 10, scale = 2)
    @Setter
    private BigDecimal estimatedHours;

    @Column(name = "logged_hours", nullable = false, precision = 10, scale = 2)
    @Setter
    private BigDecimal loggedHours;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
