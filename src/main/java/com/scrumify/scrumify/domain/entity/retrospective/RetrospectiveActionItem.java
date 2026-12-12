package com.scrumify.scrumify.domain.entity.retrospective;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.github.f4b6a3.uuid.UuidCreator;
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
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "retrospective_action_items")
@Getter
public class RetrospectiveActionItem {

    public RetrospectiveActionItem() {
        Instant now = Instant.now();
        this.id = UuidCreator.getTimeOrderedEpoch(now);
        this.status = ActionItemStatus.OPEN;
        this.createdAt = now;
        this.updatedAt = now;
    }

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "retrospective_id", nullable = false)
    @Setter
    private SprintRetrospective retrospective;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "improvement_item_id", nullable = false)
    @Setter
    private RetrospectiveItem improvementItem;

    @Column(nullable = false, length = 256)
    @Setter
    private String title;

    @Column(columnDefinition = "text")
    @Setter
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assignee_id", nullable = false)
    @Setter
    private User assignee;

    @Column(name = "due_date")
    @Setter
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    @Setter
    private ActionItemStatus status;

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
