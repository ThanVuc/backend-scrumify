package com.scrumify.scrumify.domain.entity.retrospective;

import java.time.Instant;
import java.util.UUID;

import com.github.f4b6a3.uuid.UuidCreator;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;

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
@Table(name = "sprint_retrospectives", uniqueConstraints = @UniqueConstraint(
        name = "uq_sprint_retrospectives_sprint_id",
        columnNames = {"sprint_id"}))
@Getter
public class SprintRetrospective {

    public SprintRetrospective() {
        Instant now = Instant.now();
        this.id = UuidCreator.getTimeOrderedEpoch(now);
        this.status = RetrospectiveStatus.COLLECTING;
        this.createdAt = now;
        this.updatedAt = now;
    }

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    @Setter
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sprint_id", nullable = false)
    @Setter
    private Sprint sprint;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    @Setter
    private RetrospectiveStatus status;

    @Column(name = "completed_at")
    @Setter
    private Instant completedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public void touchUpdatedAt() {
        this.updatedAt = Instant.now();
    }
}
