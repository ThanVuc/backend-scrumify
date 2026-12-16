package com.scrumify.scrumify.domain.entity.dailynews;

import java.time.Instant;
import java.util.UUID;

import com.github.f4b6a3.uuid.UuidCreator;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "user_project_visits", uniqueConstraints = @UniqueConstraint(
        name = "uq_user_project_visits_user_id_project_id",
        columnNames = {"user_id", "project_id"}))
@Getter
public class UserProjectVisit {

    public UserProjectVisit() {
        Instant now = Instant.now();
        this.id = UuidCreator.getTimeOrderedEpoch(now);
        this.lastVisitedAt = now;
        this.createdAt = now;
    }

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @Setter
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    @Setter
    private Project project;

    @Column(name = "last_visited_at", nullable = false)
    @Setter
    private Instant lastVisitedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
