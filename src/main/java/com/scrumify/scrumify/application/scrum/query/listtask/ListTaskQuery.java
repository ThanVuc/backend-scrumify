package com.scrumify.scrumify.application.scrum.query.listtask;

import java.util.UUID;

import com.scrumify.scrumify.domain.entity.task.TaskPriority;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;

public record ListTaskQuery(
        UUID projectId,
        UUID pbiId,
        Boolean isDebt,
        TaskStatus status,
        TaskPriority priority,
        UUID assigneeId,
        UUID sprintId,
        String search,
        TaskSort sort,
        int page,
        int size,
        boolean pageIgnore) {
}
