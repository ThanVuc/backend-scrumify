package com.scrumify.scrumify.application.statistic.model;

import java.math.BigDecimal;
import java.util.UUID;

public record SprintCompletionSnapshotData(
        UUID sprintId,
        int committedStoryPoints,
        int deliveredStoryPoints,
        int committedPbisCount,
        int completedPbisCount,
        int totalTasksCount,
        int completedTasksCount,
        BigDecimal estimatedHours,
        BigDecimal loggedHours) {
}
