package com.scrumify.scrumify.domain.entity.retrospective;

import java.time.Instant;
import java.util.UUID;

import com.github.f4b6a3.uuid.UuidCreator;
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
@Table(name = "retrospective_submissions", uniqueConstraints = @UniqueConstraint(
        name = "uq_retrospective_submissions_retro_id_user_id",
        columnNames = {"retrospective_id", "user_id"}))
@Getter
public class RetrospectiveSubmission {

    public RetrospectiveSubmission() {
        Instant now = Instant.now();
        this.id = UuidCreator.getTimeOrderedEpoch(now);
        this.submittedAt = now;
    }

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "retrospective_id", nullable = false)
    @Setter
    private SprintRetrospective retrospective;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @Setter
    private User user;

    @Column(name = "submitted_at", nullable = false)
    @Setter
    private Instant submittedAt;
}
