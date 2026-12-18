package com.scrumify.scrumify.application.dailycheckin.command.completedailycheckin;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.dailycheckin.repository.DailyCheckinRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.application.scrum.repository.WorklogRepository;
import com.scrumify.scrumify.domain.entity.dailycheckin.DailyCheckin;
import com.scrumify.scrumify.domain.entity.dailycheckin.DailyCheckinStatus;
import com.scrumify.scrumify.domain.entity.dailycheckin.NoWorklogReason;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.entity.task.Task;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.worklog.Worklog;
import com.scrumify.scrumify.domain.exception.DailyCheckinAlreadyCompletedException;
import com.scrumify.scrumify.domain.exception.DailyCheckinReasonRequiredException;
import com.scrumify.scrumify.domain.exception.DailyCheckinTaskForbiddenException;
import com.scrumify.scrumify.domain.exception.FieldValidationException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.SprintNotFoundException;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class CompleteDailyCheckinCommandHandler {
    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final SprintRepository sprintRepository;
    private final DailyCheckinRepository dailyCheckinRepository;
    private final TaskRepository taskRepository;
    private final WorklogRepository worklogRepository;
    private final Clock clock;

    @Autowired
    public CompleteDailyCheckinCommandHandler(
            CurrentUserService currentUserService,
            UserRepository userRepository,
            ProjectRepository projectRepository,
            SprintRepository sprintRepository,
            DailyCheckinRepository dailyCheckinRepository,
            TaskRepository taskRepository,
            WorklogRepository worklogRepository) {
        this(currentUserService, userRepository, projectRepository, sprintRepository,
                dailyCheckinRepository, taskRepository, worklogRepository, Clock.systemUTC());
    }

    public CompleteDailyCheckinCommandHandler(
            CurrentUserService currentUserService,
            UserRepository userRepository,
            ProjectRepository projectRepository,
            SprintRepository sprintRepository,
            DailyCheckinRepository dailyCheckinRepository,
            TaskRepository taskRepository,
            WorklogRepository worklogRepository,
            Clock clock) {
        this.currentUserService = currentUserService;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.sprintRepository = sprintRepository;
        this.dailyCheckinRepository = dailyCheckinRepository;
        this.taskRepository = taskRepository;
        this.worklogRepository = worklogRepository;
        this.clock = clock;
    }

    @Transactional
    public DailyCheckinResult handle(CompleteDailyCheckinCommand command) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        UUID userId = claim.id();
        User user = userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);

        UUID projectId = command.projectId();
        UUID sprintId = command.sprintId();
        projectRepository.findDetailByIdAndUserId(projectId, userId)
                .orElseThrow(ProjectNotFoundException::new);
        Sprint sprint = sprintRepository.findByIdAndProjectId(sprintId, projectId)
                .orElseThrow(SprintNotFoundException::new);

        LocalDate checkinDate = LocalDate.now(clock);
        LocalDate targetDate = checkinDate.minusDays(1);

        if (dailyCheckinRepository.existsByUserIdAndSprintIdAndCheckinDate(userId, sprintId, checkinDate)) {
            throw new DailyCheckinAlreadyCompletedException();
        }

        BigDecimal existingTargetDateHours = worklogRepository
                .findByAssigneeIdAndSprintIdAndLogDate(userId, sprintId, targetDate)
                .stream()
                .map(w -> w.getTimeHours() == null ? BigDecimal.ZERO : w.getTimeHours())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal newlyLoggedHours = BigDecimal.ZERO;
        List<CompleteDailyCheckinCommand.TaskUpdateItem> updates = command.taskUpdates();
        if (updates != null) {
            for (CompleteDailyCheckinCommand.TaskUpdateItem item : updates) {
                if (item.logDate() != null && item.logDate().isAfter(checkinDate)) {
                    throw new FieldValidationException("logDate", "Log date cannot exceed today's check-in date");
                }

                Task task = taskRepository.findActiveById(item.taskId())
                        .orElseThrow(TaskNotFoundException::new);
                if (task.getPbi().getArchivedAt() != null
                        || task.getPbi().getSprint() == null
                        || !task.getPbi().getSprint().getId().equals(sprintId)
                        || task.getPbi().getSprint().getStatus() != SprintStatus.ACTIVE) {
                    throw new TaskNotFoundException();
                }

                if (task.getAssignee() == null || !task.getAssignee().getId().equals(userId)) {
                    throw new DailyCheckinTaskForbiddenException();
                }

                if (item.status() != null) {
                    if (item.status() == TaskStatus.DONE) {
                        if (task.getStatus() != TaskStatus.DONE || task.getCompletedAt() == null) {
                            task.setCompletedAt(Instant.now(clock));
                        }
                    } else {
                        task.setCompletedAt(null);
                    }
                    task.setStatus(item.status());
                    task.touchUpdatedAt();
                    taskRepository.save(task);
                }

                if (item.timeHours() != null) {
                    LocalDate effectiveLogDate = item.logDate() != null ? item.logDate() : targetDate;
                    Worklog worklog = new Worklog();
                    worklog.setTask(task);
                    worklog.setAssignee(user);
                    worklog.setTimeHours(item.timeHours());
                    worklog.setLogDate(effectiveLogDate);
                    worklog.setDescription(item.description());
                    worklogRepository.save(worklog);

                    newlyLoggedHours = newlyLoggedHours.add(item.timeHours());
                }
            }
        }

        BigDecimal totalLoggedHours = existingTargetDateHours.add(newlyLoggedHours);
        int assignedTasksCount = taskRepository.findActiveAssignedToUserInSprint(userId, sprintId).size();

        DailyCheckinStatus status;
        NoWorklogReason reason = null;
        String customReason = null;

        if (totalLoggedHours.compareTo(BigDecimal.ZERO) > 0) {
            status = DailyCheckinStatus.LOGGED;
        } else if (assignedTasksCount == 0) {
            status = DailyCheckinStatus.ACKNOWLEDGED;
        } else {
            if (command.noWorklogReason() == null) {
                throw new DailyCheckinReasonRequiredException();
            }
            reason = command.noWorklogReason();
            if (reason == NoWorklogReason.OTHER) {
                if (command.customReason() == null || command.customReason().isBlank()) {
                    throw new FieldValidationException(
                            "customReason", "Custom reason is required when noWorklogReason is OTHER");
                }
                customReason = command.customReason().trim();
            }
            status = DailyCheckinStatus.NO_WORKLOG_REASON;
        }

        DailyCheckin checkin = new DailyCheckin();
        checkin.setUser(user);
        checkin.setSprint(sprint);
        checkin.setCheckinDate(checkinDate);
        checkin.setTargetDate(targetDate);
        checkin.setStatus(status);
        checkin.setNoWorklogReason(reason);
        checkin.setCustomReason(customReason);
        checkin.setCompletedAt(Instant.now(clock));

        return DailyCheckinResult.from(dailyCheckinRepository.save(checkin));
    }
}
