package com.scrumify.scrumify.application.dailycheckin.query.gettodaydailycheckin;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.dailycheckin.command.completedailycheckin.DailyCheckinResult;
import com.scrumify.scrumify.application.dailycheckin.repository.DailyCheckinRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.application.scrum.repository.WorklogRepository;
import com.scrumify.scrumify.domain.entity.dailycheckin.DailyCheckin;
import com.scrumify.scrumify.domain.entity.dailycheckin.DailyCheckinScenario;
import com.scrumify.scrumify.domain.entity.task.Task;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.worklog.Worklog;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.SprintNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

@Service
public class GetTodayDailyCheckinQueryHandler {
    private final CurrentUserService currentUserService;
    private final ProjectRepository projectRepository;
    private final SprintRepository sprintRepository;
    private final DailyCheckinRepository dailyCheckinRepository;
    private final TaskRepository taskRepository;
    private final WorklogRepository worklogRepository;
    private final Clock clock;

    @Autowired
    public GetTodayDailyCheckinQueryHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            SprintRepository sprintRepository,
            DailyCheckinRepository dailyCheckinRepository,
            TaskRepository taskRepository,
            WorklogRepository worklogRepository) {
        this(currentUserService, projectRepository, sprintRepository,
                dailyCheckinRepository, taskRepository, worklogRepository, Clock.systemUTC());
    }

    public GetTodayDailyCheckinQueryHandler(
            CurrentUserService currentUserService,
            ProjectRepository projectRepository,
            SprintRepository sprintRepository,
            DailyCheckinRepository dailyCheckinRepository,
            TaskRepository taskRepository,
            WorklogRepository worklogRepository,
            Clock clock) {
        this.currentUserService = currentUserService;
        this.projectRepository = projectRepository;
        this.sprintRepository = sprintRepository;
        this.dailyCheckinRepository = dailyCheckinRepository;
        this.taskRepository = taskRepository;
        this.worklogRepository = worklogRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public DailyCheckinTodayResult handle(GetTodayDailyCheckinQuery query) {
        var claim = currentUserService.getCurrentUser();
        if (claim == null) {
            throw new UserNotFoundException();
        }

        UUID userId = claim.id();
        UUID projectId = query.projectId();
        UUID sprintId = query.sprintId();
        projectRepository.findDetailByIdAndUserId(projectId, userId)
                .orElseThrow(ProjectNotFoundException::new);
        sprintRepository.findByIdAndProjectId(sprintId, projectId)
                .orElseThrow(SprintNotFoundException::new);

        LocalDate checkinDate = LocalDate.now(clock);
        LocalDate targetDate = checkinDate.minusDays(1);

        DailyCheckin existing = dailyCheckinRepository
                .findByUserIdAndSprintIdAndCheckinDate(userId, sprintId, checkinDate)
                .orElse(null);

        List<Task> tasks = taskRepository.findActiveAssignedToUserInSprint(userId, sprintId);
        List<Worklog> worklogs = worklogRepository.findByAssigneeIdAndSprintIdAndLogDate(
                userId, sprintId, targetDate);

        Map<UUID, BigDecimal> targetDateHoursByTaskId = new HashMap<>();
        BigDecimal totalLoggedHours = BigDecimal.ZERO;
        for (Worklog worklog : worklogs) {
            BigDecimal hours = worklog.getTimeHours() == null ? BigDecimal.ZERO : worklog.getTimeHours();
            totalLoggedHours = totalLoggedHours.add(hours);
            targetDateHoursByTaskId.merge(worklog.getTask().getId(), hours, BigDecimal::add);
        }

        Map<UUID, BigDecimal> totalHoursByTaskId = tasks.isEmpty()
                ? Map.of()
                : worklogRepository.sumTimeHoursByTaskIdIn(tasks.stream().map(Task::getId).toList());

        List<Task> sortedTasks = tasks.stream()
                .filter(task -> !(task.getStatus() == TaskStatus.DONE
                        && totalHoursByTaskId.getOrDefault(task.getId(), BigDecimal.ZERO)
                                .compareTo(BigDecimal.ZERO) > 0))
                .sorted(Comparator
                        .comparing((Task t) -> hasWorklog(targetDateHoursByTaskId, t.getId()))
                        .thenComparing(t -> t.getUpdatedAt() != null ? t.getUpdatedAt() : t.getCreatedAt(),
                                Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        List<DailyCheckinTodayResult.TaskItemResult> assignedTasks = sortedTasks.stream()
                .map(task -> {
                    BigDecimal taskTotalLoggedHours = totalHoursByTaskId.getOrDefault(task.getId(), BigDecimal.ZERO);
                    boolean hasWorklog = hasWorklog(targetDateHoursByTaskId, task.getId());
                    return new DailyCheckinTodayResult.TaskItemResult(
                            task.getId(),
                            task.getPbi().getBacklog().getProject().getId(),
                            task.getCode(),
                            task.getTitle(),
                            task.getStatus().name(),
                            taskTotalLoggedHours,
                            hasWorklog);
                })
                .toList();

        int assignedTasksCount = assignedTasks.size();
        int loggedTasksCount = (int) assignedTasks.stream()
                .filter(DailyCheckinTodayResult.TaskItemResult::hasWorklog)
                .count();

        boolean required = existing == null;
        DailyCheckinScenario scenario;
        if (existing != null) {
            scenario = DailyCheckinScenario.COMPLETED;
        } else if (assignedTasksCount == 0 && totalLoggedHours.compareTo(BigDecimal.ZERO) == 0) {
            scenario = DailyCheckinScenario.NO_ASSIGNED_TASKS;
        } else if (totalLoggedHours.compareTo(BigDecimal.ZERO) > 0) {
            scenario = DailyCheckinScenario.PARTIAL_WORKLOG;
        } else {
            scenario = DailyCheckinScenario.NO_WORKLOG;
        }

        return new DailyCheckinTodayResult(
                required,
                sprintId,
                checkinDate,
                targetDate,
                scenario.name(),
                new DailyCheckinTodayResult.SummaryResult(assignedTasksCount, loggedTasksCount, totalLoggedHours),
                assignedTasks,
                existing == null ? null : DailyCheckinResult.from(existing));
    }

    private static boolean hasWorklog(Map<UUID, BigDecimal> hoursByTaskId, UUID taskId) {
        return hoursByTaskId.getOrDefault(taskId, BigDecimal.ZERO).compareTo(BigDecimal.ZERO) > 0;
    }
}
