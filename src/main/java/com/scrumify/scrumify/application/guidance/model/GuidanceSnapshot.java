package com.scrumify.scrumify.application.guidance.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;

public record GuidanceSnapshot(
        UUID projectId,
        GuidanceContext context,
        UUID requestedEntityId,
        boolean targetValid,
        List<PbiItem> pbis,
        Set<UUID> pbiIdsWithActiveTasks,
        List<TaskItem> tasks,
        Map<UUID, BigDecimal> loggedHoursByTaskId,
        List<SprintItem> sprints) {

    public record PbiItem(
            UUID id,
            String code,
            String title,
            PbiStatus status,
            Integer storyPoints,
            UUID sprintId,
            SprintStatus sprintStatus) {
    }

    public record TaskItem(
            UUID id,
            String code,
            String title,
            TaskStatus status,
            boolean assigned,
            BigDecimal estimatedTimeHour) {
    }

    public record SprintItem(
            UUID id,
            String code,
            String name,
            SprintStatus status,
            String goal) {
    }
}
