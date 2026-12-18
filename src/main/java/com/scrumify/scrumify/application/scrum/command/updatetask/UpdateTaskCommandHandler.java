package com.scrumify.scrumify.application.scrum.command.updatetask;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.scrum.query.detailpbi.TaskItemResult;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.application.scrum.repository.WorklogRepository;
import com.scrumify.scrumify.domain.entity.task.Task;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.exception.FieldValidationException;
import com.scrumify.scrumify.domain.exception.InvalidAssigneeException;
import com.scrumify.scrumify.domain.exception.InvalidTaskReorderException;
import com.scrumify.scrumify.domain.exception.PbiLockedException;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class UpdateTaskCommandHandler {
    private static final int POSITION_STEP = 1000;

    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final MemberRepository memberRepository;
    private final PbiRepository pbiRepository;
    private final UserRepository userRepository;
    private final WorklogRepository worklogRepository;

    public UpdateTaskCommandHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            TaskRepository taskRepository,
            MemberRepository memberRepository,
            PbiRepository pbiRepository,
            UserRepository userRepository,
            WorklogRepository worklogRepository) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.memberRepository = memberRepository;
        this.pbiRepository = pbiRepository;
        this.userRepository = userRepository;
        this.worklogRepository = worklogRepository;
    }

    @Transactional
    public TaskItemResult handle(UpdateTaskCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        projectRepository.findDetailByIdAndUserId(command.projectId(), claim.id())
                .orElseThrow(ProjectNotFoundException::new);

        var task = taskRepository.findById(command.taskId())
                .orElseThrow(TaskNotFoundException::new);

        if (!task.getPbi().getBacklog().getProject().getId().equals(command.projectId())) {
            throw new TaskNotFoundException();
        }
        if (task.getPbi().isLocked()) {
            throw new PbiLockedException();
        }

        if (Boolean.TRUE.equals(command.archived())) {
            if (task.getArchivedAt() == null) {
                task.setArchivedAt(Instant.now());
                task.touchUpdatedAt();
                task = taskRepository.save(task);
            }
            return TaskItemResult.from(task);
        }

        if (task.getArchivedAt() != null) {
            throw new TaskNotFoundException();
        }

        TaskStatus previousStatus = task.getStatus();
        UUID previousSprintId = task.getPbi().getSprint() == null ? null : task.getPbi().getSprint().getId();

        if (command.pbiIdPresent() && command.pbiId() != null) {
            var targetPbi = pbiRepository.findActiveById(command.pbiId())
                    .orElseThrow(PbiNotFoundException::new);
            if (!targetPbi.getBacklog().getProject().getId().equals(command.projectId())) {
                throw new PbiNotFoundException();
            }
            task.setPbi(targetPbi);
        }

        if (command.assigneeIdPresent()) {
            if (command.assigneeId() == null) {
                task.setAssignee(null);
            } else {
                var assignee = userRepository.findById(command.assigneeId())
                        .filter(u -> u.getStatus() == UserStatus.ACTIVE)
                        .orElseThrow(InvalidAssigneeException::new);
                if (!memberRepository.existsByProjectIdAndUserId(command.projectId(), assignee.getId())) {
                    throw new InvalidAssigneeException();
                }
                task.setAssignee(assignee);
            }
        }

        if (command.titlePresent()) {
            task.setTitle(command.title().trim());
        }
        if (command.descriptionPresent()) {
            task.setDescription(command.description());
        }
        if (command.statusPresent()) {
            if (command.status() == TaskStatus.DONE) {
                if (previousStatus != TaskStatus.DONE || task.getCompletedAt() == null) {
                    task.setCompletedAt(Instant.now());
                }
            } else {
                task.setCompletedAt(null);
            }
            task.setStatus(command.status());
        }
        if (command.isDebtPresent()) {
            task.setDebt(Boolean.TRUE.equals(command.isDebt()));
        }
        if (command.workTypePresent() && command.workType() != null) {
            task.setWorkType(command.workType());
        }
        if (command.startDatePresent()) {
            task.setStartDate(command.startDate());
        }
        if (command.dueDatePresent()) {
            task.setDueDate(command.dueDate());
        }
        if (command.priorityPresent()) {
            task.setPriority(command.priority());
        }
        if (command.estimatedTimeHourPresent()) {
            task.setEstimatedTimeHour(command.estimatedTimeHour());
        }

        TaskStatus targetStatus = task.getStatus();
        UUID targetSprintId = task.getPbi().getSprint() == null ? null : task.getPbi().getSprint().getId();

        if (!command.moveBelowTaskIdPresent()) {
            if (targetStatus != previousStatus || !Objects.equals(targetSprintId, previousSprintId)) {
                int appendedPosition = taskRepository.findMaxPositionInColumnExcludingTask(
                                command.projectId(), targetSprintId, targetStatus, task.getId())
                        .map(max -> max + POSITION_STEP)
                        .orElse(POSITION_STEP);
                task.setPosition(appendedPosition);
            }
        } else if (command.moveBelowTaskId() == null) {
            List<Task> columnTasks = taskRepository.findActiveInColumnExcludingTaskOrdered(
                    command.projectId(), targetSprintId, targetStatus, task.getId());
            int topPosition = columnTasks.isEmpty()
                    ? POSITION_STEP
                    : columnTasks.get(0).getPosition() - POSITION_STEP;
            task.setPosition(topPosition);
        } else {
            if (command.moveBelowTaskId().equals(task.getId())) {
                throw new FieldValidationException("moveBelowTaskId", "moveBelowTaskId must not equal taskId");
            }
            var prevTask = taskRepository.findActiveById(command.moveBelowTaskId())
                    .orElseThrow(TaskNotFoundException::new);
            if (!prevTask.getPbi().getBacklog().getProject().getId().equals(command.projectId())) {
                throw new TaskNotFoundException();
            }
            UUID prevSprintId = prevTask.getPbi().getSprint() == null ? null : prevTask.getPbi().getSprint().getId();
            if (!Objects.equals(prevSprintId, targetSprintId) || prevTask.getStatus() != targetStatus) {
                throw new InvalidTaskReorderException(
                        "Anchor task must belong to the same sprint and target status column");
            }

            List<Task> columnTasks = taskRepository.findActiveInColumnExcludingTaskOrdered(
                    command.projectId(), targetSprintId, targetStatus, task.getId());
            int prevIndex = -1;
            for (int i = 0; i < columnTasks.size(); i++) {
                if (columnTasks.get(i).getId().equals(prevTask.getId())) {
                    prevIndex = i;
                    break;
                }
            }
            if (prevIndex < 0) {
                throw new InvalidTaskReorderException("Anchor task not found in target column");
            }

            Task nextTask = prevIndex + 1 < columnTasks.size() ? columnTasks.get(prevIndex + 1) : null;
            if (nextTask == null) {
                task.setPosition(prevTask.getPosition() + POSITION_STEP);
            } else if (nextTask.getPosition() - prevTask.getPosition() >= 2) {
                int gap = nextTask.getPosition() - prevTask.getPosition();
                task.setPosition(prevTask.getPosition() + gap / 2);
            } else {
                List<Task> rebalanced = new ArrayList<>(columnTasks.size() + 1);
                for (int i = 0; i <= prevIndex; i++) {
                    rebalanced.add(columnTasks.get(i));
                }
                rebalanced.add(task);
                for (int i = prevIndex + 1; i < columnTasks.size(); i++) {
                    rebalanced.add(columnTasks.get(i));
                }
                for (int i = 0; i < rebalanced.size(); i++) {
                    rebalanced.get(i).setPosition((i + 1) * POSITION_STEP);
                }
                task.touchUpdatedAt();
                taskRepository.saveAll(rebalanced);
                return toResultWithLoggedHours(task);
            }
        }

        task.touchUpdatedAt();
        var savedTask = taskRepository.save(task);
        return toResultWithLoggedHours(savedTask);
    }

    private TaskItemResult toResultWithLoggedHours(Task task) {
        BigDecimal loggedHours = worklogRepository.sumTimeHoursByTaskIdIn(List.of(task.getId()))
                .getOrDefault(task.getId(), BigDecimal.ZERO);
        return TaskItemResult.from(task, loggedHours);
    }
}
