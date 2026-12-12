package com.scrumify.scrumify.domain.entity.retrospective;

import java.time.Instant;
import java.util.UUID;

import com.github.f4b6a3.uuid.UuidCreator;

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
@Table(name = "retrospective_items")
@Getter
public class RetrospectiveItem {

    public RetrospectiveItem() {
        Instant now = Instant.now();
        this.id = UuidCreator.getTimeOrderedEpoch(now);
        this.dismissed = false;
        this.createdAt = now;
    }

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "retrospective_id", nullable = false)
    @Setter
    private SprintRetrospective retrospective;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    @Setter
    private RetrospectiveItemCategory category;

    @Column(nullable = false, columnDefinition = "text")
    @Setter
    private String content;

    @Column(name = "is_dismissed", nullable = false)
    @Setter
    private boolean dismissed;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
