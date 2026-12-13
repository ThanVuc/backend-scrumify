package com.scrumify.scrumify.domain.entity.dailynote;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.github.f4b6a3.uuid.UuidCreator;
import com.scrumify.scrumify.domain.entity.project.Project;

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
@Table(name = "project_daily_notes", uniqueConstraints = @UniqueConstraint(
        name = "uq_project_daily_notes_project_id_note_date",
        columnNames = {"project_id", "note_date"}))
@Getter
public class ProjectDailyNote {

    public ProjectDailyNote() {
        Instant now = Instant.now();
        this.id = UuidCreator.getTimeOrderedEpoch(now);
        this.whatWeDid = "";
        this.whatsNext = "";
        this.version = 0L;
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

    @Column(name = "note_date", nullable = false)
    @Setter
    private LocalDate noteDate;

    @Column(name = "what_we_did", nullable = false, columnDefinition = "text")
    @Setter
    private String whatWeDid;

    @Column(name = "whats_next", nullable = false, columnDefinition = "text")
    @Setter
    private String whatsNext;

    @Column(nullable = false)
    @Setter
    private long version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @Setter
    private Instant updatedAt;
}
