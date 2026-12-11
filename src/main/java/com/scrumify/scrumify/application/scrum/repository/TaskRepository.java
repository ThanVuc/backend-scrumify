package com.scrumify.scrumify.application.scrum.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.scrumify.scrumify.application.common.model.PageSlice;
import com.scrumify.scrumify.application.scrum.query.listtask.TaskSort;
import com.scrumify.scrumify.domain.entity.task.Task;
import com.scrumify.scrumify.domain.entity.task.TaskPriority;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.task.TaskWorkType;

public interface TaskRepository {
    Task save(Task task);
    List<Task> saveAll(List<Task> tasks);
    Optional<Task> findById(UUID taskId);
    Optional<Task> findActiveById(UUID taskId);
    List<Task> findActiveByPbiIdOrderByCreatedAtAsc(UUID pbiId);
    List<Task> findActiveAssignedToUser(UUID userId);
    List<Task> findActiveAssignedToUserInSprint(UUID userId, UUID sprintId);
    boolean existsActiveByProjectId(UUID projectId);
    Set<UUID> findPbiIdsWithActiveTasksByProjectId(UUID projectId);
    List<Task> findActiveInActiveSprintByProjectId(UUID projectId);
    Optional<Integer> findMaxPositionInColumn(UUID projectId, UUID sprintId, TaskStatus status);
    Optional<Integer> findMaxPositionInColumnExcludingTask(
            UUID projectId, UUID sprintId, TaskStatus status, UUID excludeTaskId);
    List<Task> findActiveInColumnExcludingTaskOrdered(
            UUID projectId, UUID sprintId, TaskStatus status, UUID excludeTaskId);
    PageSlice<Task> findActiveForUser(
            UUID userId,
            UUID projectId,
            UUID pbiId,
            Boolean isDebt,
            TaskWorkType workType,
            TaskStatus status,
            TaskPriority priority,
            UUID assigneeId,
            UUID sprintId,
            String search,
            TaskSort sort,
            int page,
            int size,
            boolean pageIgnore);
}
