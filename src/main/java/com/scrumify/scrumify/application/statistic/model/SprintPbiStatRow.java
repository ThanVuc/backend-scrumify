package com.scrumify.scrumify.application.statistic.model;

import java.time.Instant;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;

public record SprintPbiStatRow(
        UUID id,
        PbiStatus status,
        Integer storyPoints,
        Instant completedAt) {
}
