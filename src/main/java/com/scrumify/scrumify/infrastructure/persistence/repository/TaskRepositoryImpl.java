package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.common.model.PageSlice;
import com.scrumify.scrumify.application.common.model.PaginationResult;
import com.scrumify.scrumify.application.scrum.query.listtask.TaskSort;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.domain.entity.task.Task;
import com.scrumify.scrumify.domain.entity.task.TaskPriority;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.task.TaskWorkType;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaTaskRepository;

@Repository
public class TaskRepositoryImpl implements TaskRepository {
    private final JpaTaskRepository jpaTaskRepository;

    public TaskRepositoryImpl(JpaTaskRepository jpaTaskRepository) {
        this.jpaTaskRepository = jpaTaskRepository;
    }

    @Override
    public Task save(Task task) {
        return jpaTaskRepository.save(task);
    }

    @Override
    public List<Task> saveAll(List<Task> tasks) {
        return jpaTaskRepository.saveAll(tasks);
    }

    @Override
    public Optional<Task> findById(UUID taskId) {
        return jpaTaskRepository.findByIdWithDetails(taskId);
    }

    @Override
    public Optional<Task> findActiveById(UUID taskId) {
        return jpaTaskRepository.findActiveByIdWithDetails(taskId);
    }

    @Override
    public List<Task> findActiveByPbiIdOrderByCreatedAtAsc(UUID pbiId) {
        return jpaTaskRepository.findActiveByPbiIdOrderByCreatedAtAsc(pbiId);
    }

    @Override
    public Optional<Integer> findMaxPositionInColumn(UUID projectId, UUID sprintId, TaskStatus status) {
        return sprintId != null
                ? jpaTaskRepository.findMaxPositionInColumnWithSprint(projectId, sprintId, status)
                : jpaTaskRepository.findMaxPositionInColumnWithoutSprint(projectId, status);
    }

    @Override
    public Optional<Integer> findMaxPositionInColumnExcludingTask(
            UUID projectId, UUID sprintId, TaskStatus status, UUID excludeTaskId) {
        return sprintId != null
                ? jpaTaskRepository.findMaxPositionInColumnExcludingTaskWithSprint(
                        projectId, sprintId, status, excludeTaskId)
                : jpaTaskRepository.findMaxPositionInColumnExcludingTaskWithoutSprint(
                        projectId, status, excludeTaskId);
    }

    @Override
    public List<Task> findActiveInColumnExcludingTaskOrdered(
            UUID projectId, UUID sprintId, TaskStatus status, UUID excludeTaskId) {
        return sprintId != null
                ? jpaTaskRepository.findActiveInColumnExcludingTaskOrderedWithSprint(
                        projectId, sprintId, status, excludeTaskId)
                : jpaTaskRepository.findActiveInColumnExcludingTaskOrderedWithoutSprint(
                        projectId, status, excludeTaskId);
    }

    @Override
    public PageSlice<Task> findActiveForUser(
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
            boolean pageIgnore) {
        boolean hasSearch = search != null && !search.isBlank();
        String searchPattern = hasSearch ? "%" + search.trim().toLowerCase(Locale.ROOT) + "%" : "";
        String sortKey = (sort == null ? TaskSort.UPDATED_AT_DESC : sort).name();
        if (pageIgnore) {
            List<Task> items = jpaTaskRepository.findActiveForUser(
                    userId, projectId, pbiId, isDebt, workType, status, priority, assigneeId, sprintId,
                    hasSearch, searchPattern, sortKey, Pageable.unpaged());
            return new PageSlice<>(items, null);
        }
        long total = jpaTaskRepository.countActiveForUser(
                userId, projectId, pbiId, isDebt, workType, status, priority, assigneeId, sprintId,
                hasSearch, searchPattern);
        if (total == 0) {
            return new PageSlice<>(List.of(), PaginationResult.of(page, size, 0));
        }
        List<Task> items = jpaTaskRepository.findActiveForUser(
                userId, projectId, pbiId, isDebt, workType, status, priority, assigneeId, sprintId,
                hasSearch, searchPattern, sortKey, PageRequest.of(page - 1, size));
        return new PageSlice<>(items, PaginationResult.of(page, size, total));
    }

    @Override
    public List<Task> findActiveAssignedToUser(UUID userId) {
        return jpaTaskRepository.findActiveAssignedToUser(userId);
    }

    @Override
    public List<Task> findActiveAssignedToUserInSprint(UUID userId, UUID sprintId) {
        return jpaTaskRepository.findActiveAssignedToUserInSprint(userId, sprintId);
    }

    @Override
    public boolean existsActiveByProjectId(UUID projectId) {
        return jpaTaskRepository.existsActiveByProjectId(projectId);
    }

    @Override
    public Set<UUID> findPbiIdsWithActiveTasksByProjectId(UUID projectId) {
        return jpaTaskRepository.findPbiIdsWithActiveTasksByProjectId(projectId);
    }

    @Override
    public List<Task> findActiveInActiveSprintByProjectId(UUID projectId) {
        return jpaTaskRepository.findActiveInActiveSprintByProjectId(projectId);
    }
}
