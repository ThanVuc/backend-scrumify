package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.domain.entity.task.Task;
import com.scrumify.scrumify.domain.entity.task.TaskPriority;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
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
    public List<Task> findActiveForUser(
            UUID userId,
            UUID projectId,
            UUID pbiId,
            Boolean isDebt,
            TaskStatus status,
            TaskPriority priority,
            UUID assigneeId,
            UUID sprintId,
            String search) {
        boolean hasSearch = search != null && !search.isBlank();
        String searchPattern = hasSearch ? "%" + search.trim().toLowerCase(Locale.ROOT) + "%" : "";
        return jpaTaskRepository.findActiveForUser(
                userId,
                projectId,
                pbiId,
                isDebt,
                status,
                priority,
                assigneeId,
                sprintId,
                hasSearch,
                searchPattern);
    }
}
