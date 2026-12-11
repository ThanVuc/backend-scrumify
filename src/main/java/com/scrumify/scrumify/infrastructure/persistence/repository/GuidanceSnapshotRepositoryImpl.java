package com.scrumify.scrumify.infrastructure.persistence.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.scrumify.scrumify.application.guidance.model.GuidanceContext;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot.PbiItem;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot.SprintItem;
import com.scrumify.scrumify.application.guidance.model.GuidanceSnapshot.TaskItem;
import com.scrumify.scrumify.application.guidance.repository.GuidanceSnapshotRepository;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaGuidanceSnapshotRepository;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaGuidanceSnapshotRepository.PbiProjection;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaGuidanceSnapshotRepository.SprintProjection;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaGuidanceSnapshotRepository.TaskHoursProjection;
import com.scrumify.scrumify.infrastructure.persistence.jpa.JpaGuidanceSnapshotRepository.TaskProjection;

@Repository
public class GuidanceSnapshotRepositoryImpl implements GuidanceSnapshotRepository {
    private static final List<SprintStatus> ACTIVE_OR_PLANNED_SPRINTS = List.of(
            SprintStatus.PLANNED, SprintStatus.ACTIVE);

    private final JpaGuidanceSnapshotRepository jpaRepository;

    public GuidanceSnapshotRepositoryImpl(JpaGuidanceSnapshotRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public GuidanceSnapshot loadSnapshot(UUID projectId, GuidanceContext context, UUID entityId) {
        GuidanceContext effectiveContext = context != null ? context : GuidanceContext.ALL;
        return switch (effectiveContext) {
            case PBI -> loadPbiSnapshot(projectId, entityId);
            case TASK -> loadTaskSnapshot(projectId, entityId);
            case SPRINT -> loadSprintSnapshot(projectId, entityId);
            case ALL -> loadAllSnapshot(projectId, entityId);
        };
    }

    private GuidanceSnapshot loadPbiSnapshot(UUID projectId, UUID entityId) {
        if (entityId != null) {
            var pbiOpt = jpaRepository.findActivePbiByIdAndProjectId(entityId, projectId);
            if (pbiOpt.isEmpty()) {
                return emptySnapshot(projectId, GuidanceContext.PBI, entityId, false);
            }
            Set<UUID> pbiIdsWithTasks = jpaRepository.existsActiveTaskByPbiId(entityId)
                    ? Set.of(entityId)
                    : Set.of();
            return new GuidanceSnapshot(
                    projectId,
                    GuidanceContext.PBI,
                    entityId,
                    true,
                    List.of(toPbiItem(pbiOpt.get())),
                    pbiIdsWithTasks,
                    List.of(),
                    Map.of(),
                    List.of());
        }

        List<PbiItem> pbis = jpaRepository.findActivePbisByProjectId(projectId).stream()
                .map(GuidanceSnapshotRepositoryImpl::toPbiItem)
                .toList();
        Set<UUID> pbiIdsWithTasks = jpaRepository.findPbiIdsWithActiveTasksByProjectId(projectId);
        return new GuidanceSnapshot(
                projectId,
                GuidanceContext.PBI,
                null,
                true,
                pbis,
                pbiIdsWithTasks,
                List.of(),
                Map.of(),
                List.of());
    }

    private GuidanceSnapshot loadTaskSnapshot(UUID projectId, UUID entityId) {
        if (entityId != null) {
            var taskOpt = jpaRepository.findActiveTaskByIdAndProjectId(entityId, projectId);
            if (taskOpt.isEmpty()) {
                return emptySnapshot(projectId, GuidanceContext.TASK, entityId, false);
            }
            var target = taskOpt.get();
            boolean evaluable = target.getPbiArchivedAt() == null
                    && target.getSprintStatus() == SprintStatus.ACTIVE;
            if (!evaluable) {
                return emptySnapshot(projectId, GuidanceContext.TASK, entityId, true);
            }
            TaskItem taskItem = new TaskItem(
                    target.getId(),
                    target.getCode(),
                    target.getTitle(),
                    target.getStatus(),
                    target.isAssigned(),
                    target.getEstimatedTimeHour());
            Map<UUID, BigDecimal> loggedHours = fetchLoggedHours(List.of(target.getId()));
            return new GuidanceSnapshot(
                    projectId,
                    GuidanceContext.TASK,
                    entityId,
                    true,
                    List.of(),
                    Set.of(),
                    List.of(taskItem),
                    loggedHours,
                    List.of());
        }

        List<TaskItem> tasks = jpaRepository.findActiveTasksInActiveSprintByProjectId(projectId).stream()
                .map(GuidanceSnapshotRepositoryImpl::toTaskItem)
                .toList();
        Map<UUID, BigDecimal> loggedHours = fetchLoggedHours(tasks.stream().map(TaskItem::id).toList());
        return new GuidanceSnapshot(
                projectId,
                GuidanceContext.TASK,
                null,
                true,
                List.of(),
                Set.of(),
                tasks,
                loggedHours,
                List.of());
    }

    private GuidanceSnapshot loadSprintSnapshot(UUID projectId, UUID entityId) {
        if (entityId != null) {
            var sprintOpt = jpaRepository.findSprintByIdAndProjectId(entityId, projectId);
            if (sprintOpt.isEmpty()) {
                return emptySnapshot(projectId, GuidanceContext.SPRINT, entityId, false);
            }
            SprintItem sprintItem = toSprintItem(sprintOpt.get());
            if (sprintItem.status() != SprintStatus.PLANNED && sprintItem.status() != SprintStatus.ACTIVE) {
                return emptySnapshot(projectId, GuidanceContext.SPRINT, entityId, true);
            }
            List<PbiItem> sprintPbis = jpaRepository.findActivePbisBySprintId(entityId).stream()
                    .map(GuidanceSnapshotRepositoryImpl::toPbiItem)
                    .toList();
            return new GuidanceSnapshot(
                    projectId,
                    GuidanceContext.SPRINT,
                    entityId,
                    true,
                    sprintPbis,
                    Set.of(),
                    List.of(),
                    Map.of(),
                    List.of(sprintItem));
        }

        List<SprintItem> sprints = jpaRepository
                .findSprintsByProjectIdAndStatusIn(projectId, ACTIVE_OR_PLANNED_SPRINTS).stream()
                .map(GuidanceSnapshotRepositoryImpl::toSprintItem)
                .toList();
        List<PbiItem> pbis = jpaRepository.findActivePbisByProjectId(projectId).stream()
                .map(GuidanceSnapshotRepositoryImpl::toPbiItem)
                .toList();
        return new GuidanceSnapshot(
                projectId,
                GuidanceContext.SPRINT,
                null,
                true,
                pbis,
                Set.of(),
                List.of(),
                Map.of(),
                sprints);
    }

    private GuidanceSnapshot loadAllSnapshot(UUID projectId, UUID entityId) {
        List<SprintItem> sprints = jpaRepository
                .findSprintsByProjectIdAndStatusIn(projectId, ACTIVE_OR_PLANNED_SPRINTS).stream()
                .map(GuidanceSnapshotRepositoryImpl::toSprintItem)
                .toList();
        List<PbiItem> pbis = jpaRepository.findActivePbisByProjectId(projectId).stream()
                .map(GuidanceSnapshotRepositoryImpl::toPbiItem)
                .toList();
        Set<UUID> pbiIdsWithTasks = jpaRepository.findPbiIdsWithActiveTasksByProjectId(projectId);
        List<TaskItem> tasks = jpaRepository.findActiveTasksInActiveSprintByProjectId(projectId).stream()
                .map(GuidanceSnapshotRepositoryImpl::toTaskItem)
                .toList();
        Map<UUID, BigDecimal> loggedHours = fetchLoggedHours(tasks.stream().map(TaskItem::id).toList());

        boolean targetValid = entityId == null
                || pbis.stream().anyMatch(p -> p.id().equals(entityId))
                || tasks.stream().anyMatch(t -> t.id().equals(entityId))
                || sprints.stream().anyMatch(s -> s.id().equals(entityId))
                || jpaRepository.existsActiveTaskByIdAndProjectId(entityId, projectId)
                || jpaRepository.existsSprintByIdAndProjectId(entityId, projectId);

        return new GuidanceSnapshot(
                projectId,
                GuidanceContext.ALL,
                entityId,
                targetValid,
                pbis,
                pbiIdsWithTasks,
                tasks,
                loggedHours,
                sprints);
    }

    private Map<UUID, BigDecimal> fetchLoggedHours(List<UUID> taskIds) {
        if (taskIds.isEmpty()) {
            return Map.of();
        }
        return jpaRepository.sumTimeHoursByTaskIdIn(taskIds).stream()
                .collect(Collectors.toMap(
                        TaskHoursProjection::getTaskId,
                        TaskHoursProjection::getTotalHours));
    }

    private static GuidanceSnapshot emptySnapshot(
            UUID projectId,
            GuidanceContext context,
            UUID entityId,
            boolean targetValid) {
        return new GuidanceSnapshot(
                projectId,
                context,
                entityId,
                targetValid,
                List.of(),
                Set.of(),
                List.of(),
                Map.of(),
                List.of());
    }

    private static PbiItem toPbiItem(PbiProjection p) {
        return new PbiItem(
                p.getId(),
                p.getCode(),
                p.getTitle(),
                p.getStatus(),
                p.getStoryPoints(),
                p.getSprintId(),
                p.getSprintStatus());
    }

    private static TaskItem toTaskItem(TaskProjection t) {
        return new TaskItem(
                t.getId(),
                t.getCode(),
                t.getTitle(),
                t.getStatus(),
                t.isAssigned(),
                t.getEstimatedTimeHour());
    }

    private static SprintItem toSprintItem(SprintProjection s) {
        return new SprintItem(
                s.getId(),
                s.getCode(),
                s.getName(),
                s.getStatus(),
                s.getGoal());
    }
}
