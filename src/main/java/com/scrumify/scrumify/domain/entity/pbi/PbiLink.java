package com.scrumify.scrumify.domain.entity.pbi;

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
@Table(name = "pbi_links", uniqueConstraints = @UniqueConstraint(
        name = "uq_pbi_links_source_target",
        columnNames = {"source_pbi_id", "target_pbi_id"}))
@Getter
public class PbiLink {

    public PbiLink() {
        Instant now = Instant.now();
        this.id = UuidCreator.getTimeOrderedEpoch(now);
        this.createdAt = now;
    }

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_pbi_id", nullable = false)
    @Setter
    private Pbi sourcePbi;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "target_pbi_id", nullable = false)
    @Setter
    private Pbi targetPbi;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    @Setter
    private User createdBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
