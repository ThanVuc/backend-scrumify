package com.scrumify.scrumify.application.dailycheckin.command.completedailycheckin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.JwtClaim;
import com.scrumify.scrumify.application.dailycheckin.query.gettodaydailycheckin.DailyCheckinTodayResult;
import com.scrumify.scrumify.application.dailycheckin.query.gettodaydailycheckin.GetTodayDailyCheckinQuery;
import com.scrumify.scrumify.application.dailycheckin.query.gettodaydailycheckin.GetTodayDailyCheckinQueryHandler;
import com.scrumify.scrumify.application.dailycheckin.repository.DailyCheckinRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.application.scrum.repository.WorklogRepository;
import com.scrumify.scrumify.domain.entity.backlog.Backlog;
import com.scrumify.scrumify.domain.entity.dailycheckin.DailyCheckin;
import com.scrumify.scrumify.domain.entity.dailycheckin.DailyCheckinStatus;
import com.scrumify.scrumify.domain.entity.dailycheckin.NoWorklogReason;
import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.entity.task.Task;
import com.scrumify.scrumify.domain.entity.task.TaskPriority;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.user.UserRole;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.entity.worklog.Worklog;
import com.scrumify.scrumify.domain.exception.DailyCheckinAlreadyCompletedException;
import com.scrumify.scrumify.domain.exception.DailyCheckinReasonRequiredException;
import com.scrumify.scrumify.domain.exception.DailyCheckinTaskForbiddenException;
import com.scrumify.scrumify.domain.exception.FieldValidationException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.SprintNotFoundException;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;

class DailyCheckinHandlersTests {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC);
    private static final LocalDate CHECKIN_DATE = LocalDate.of(2026, 12, 7);
    private static final LocalDate TARGET_DATE = LocalDate.of(2026, 12, 6);

    private CurrentUserService currentUserService;
    private UserRepository userRepository;
    private ProjectRepository projectRepository;
    private SprintRepository sprintRepository;
    private DailyCheckinRepository dailyCheckinRepository;
    private TaskRepository taskRepository;
    private WorklogRepository worklogRepository;

    private User user;
    private Project project;
    private Sprint activeSprint;
    private Pbi pbi;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        userRepository = mock(UserRepository.class);
        projectRepository = mock(ProjectRepository.class);
        sprintRepository = mock(SprintRepository.class);
        dailyCheckinRepository = mock(DailyCheckinRepository.class);
        taskRepository = mock(TaskRepository.class);
        worklogRepository = mock(WorklogRepository.class);

        user = new User("Alex", "alex@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        project = new Project(user, "Scrumify", "SCRUM", "desc");
        Backlog backlog = new Backlog();
        backlog.setProject(project);
        activeSprint = new Sprint();
        activeSprint.setProject(project);
        activeSprint.setStatus(SprintStatus.ACTIVE);
        pbi = new Pbi();
        pbi.setBacklog(backlog);
        pbi.setSprint(activeSprint);

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(user.getId(), user.getFullName(), user.getEmail(), "MEMBER"));
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(projectRepository.findDetailByIdAndUserId(project.getId(), user.getId()))
                .thenReturn(Optional.of(project));
        when(sprintRepository.findByIdAndProjectId(activeSprint.getId(), project.getId()))
                .thenReturn(Optional.of(activeSprint));
        when(dailyCheckinRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(taskRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(worklogRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void getToday_handlesAllScenariosOrdersTasksAndIsolatesBySprint() {
        var handler = new GetTodayDailyCheckinQueryHandler(
                currentUserService, projectRepository, sprintRepository,
                dailyCheckinRepository, taskRepository, worklogRepository, FIXED_CLOCK);
        var query = new GetTodayDailyCheckinQuery(project.getId(), activeSprint.getId());

        // 1. NO_ASSIGNED_TASKS
        when(dailyCheckinRepository.findByUserIdAndSprintIdAndCheckinDate(
                user.getId(), activeSprint.getId(), CHECKIN_DATE))
                .thenReturn(Optional.empty());
        when(taskRepository.findActiveAssignedToUserInSprint(user.getId(), activeSprint.getId()))
                .thenReturn(List.of());
        when(worklogRepository.findByAssigneeIdAndSprintIdAndLogDate(
                user.getId(), activeSprint.getId(), TARGET_DATE))
                .thenReturn(List.of());

        DailyCheckinTodayResult noTasks = handler.handle(query);
        assertThat(noTasks.required()).isTrue();
        assertThat(noTasks.sprintId()).isEqualTo(activeSprint.getId());
        assertThat(noTasks.scenario()).isEqualTo("NO_ASSIGNED_TASKS");
        assertThat(noTasks.checkinDate()).isEqualTo(CHECKIN_DATE);
        assertThat(noTasks.targetDate()).isEqualTo(TARGET_DATE);

        // 2. NO_WORKLOG
        Task t1 = buildTask("SCRUM-1", "Task 1", user);
        Task t2 = buildTask("SCRUM-2", "Task 2", user);
        Task doneWithHours = buildTask("SCRUM-3", "Done With Hours", user);
        doneWithHours.setStatus(TaskStatus.DONE);
        Task doneNoHours = buildTask("SCRUM-4", "Done No Hours", user);
        doneNoHours.setStatus(TaskStatus.DONE);
        when(taskRepository.findActiveAssignedToUserInSprint(user.getId(), activeSprint.getId()))
                .thenReturn(List.of(t1, t2, doneWithHours, doneNoHours));
        when(worklogRepository.sumTimeHoursByTaskIdIn(any()))
                .thenReturn(Map.of(doneWithHours.getId(), new BigDecimal("3.00")));

        DailyCheckinTodayResult noWorklog = handler.handle(query);
        assertThat(noWorklog.scenario()).isEqualTo("NO_WORKLOG");
        assertThat(noWorklog.summary().assignedTasksCount()).isEqualTo(3);
        assertThat(noWorklog.summary().loggedTasksCount()).isZero();
        assertThat(noWorklog.assignedTasks())
                .extracting(DailyCheckinTodayResult.TaskItemResult::id)
                .doesNotContain(doneWithHours.getId())
                .contains(doneNoHours.getId());

        // 3. PARTIAL_WORKLOG (t1 has worklog on targetDate=2.00 and total=5.50, so t2/doneNoHours come before t1)
        Worklog wl = new Worklog();
        wl.setTask(t1);
        wl.setAssignee(user);
        wl.setTimeHours(new BigDecimal("2.00"));
        wl.setLogDate(TARGET_DATE);
        when(worklogRepository.findByAssigneeIdAndSprintIdAndLogDate(
                user.getId(), activeSprint.getId(), TARGET_DATE))
                .thenReturn(List.of(wl));
        when(worklogRepository.sumTimeHoursByTaskIdIn(any()))
                .thenReturn(Map.of(
                        t1.getId(), new BigDecimal("5.50"),
                        doneWithHours.getId(), new BigDecimal("3.00")));

        DailyCheckinTodayResult partial = handler.handle(query);
        assertThat(partial.scenario()).isEqualTo("PARTIAL_WORKLOG");
        assertThat(partial.summary().loggedTasksCount()).isEqualTo(1);
        assertThat(partial.summary().totalLoggedHours()).isEqualByComparingTo("2.00");
        assertThat(partial.assignedTasks().get(2).id()).isEqualTo(t1.getId());
        assertThat(partial.assignedTasks().get(2).loggedHours()).isEqualByComparingTo("5.50");
        assertThat(partial.assignedTasks().get(2).hasWorklog()).isTrue();

        // 4. COMPLETED for activeSprint, while another sprint on the same date is still required
        DailyCheckin existing = new DailyCheckin();
        existing.setUser(user);
        existing.setSprint(activeSprint);
        existing.setCheckinDate(CHECKIN_DATE);
        existing.setTargetDate(TARGET_DATE);
        existing.setStatus(DailyCheckinStatus.LOGGED);
        existing.setCompletedAt(Instant.now(FIXED_CLOCK));
        when(dailyCheckinRepository.findByUserIdAndSprintIdAndCheckinDate(
                user.getId(), activeSprint.getId(), CHECKIN_DATE))
                .thenReturn(Optional.of(existing));

        DailyCheckinTodayResult completed = handler.handle(query);
        assertThat(completed.required()).isFalse();
        assertThat(completed.scenario()).isEqualTo("COMPLETED");
        assertThat(completed.checkin()).isNotNull();
        assertThat(completed.checkin().sprintId()).isEqualTo(activeSprint.getId());

        Sprint secondSprint = new Sprint();
        secondSprint.setProject(project);
        secondSprint.setStatus(SprintStatus.ACTIVE);
        when(sprintRepository.findByIdAndProjectId(secondSprint.getId(), project.getId()))
                .thenReturn(Optional.of(secondSprint));
        when(dailyCheckinRepository.findByUserIdAndSprintIdAndCheckinDate(
                user.getId(), secondSprint.getId(), CHECKIN_DATE))
                .thenReturn(Optional.empty());
        when(taskRepository.findActiveAssignedToUserInSprint(user.getId(), secondSprint.getId()))
                .thenReturn(List.of());
        when(worklogRepository.findByAssigneeIdAndSprintIdAndLogDate(
                user.getId(), secondSprint.getId(), TARGET_DATE))
                .thenReturn(List.of());

        DailyCheckinTodayResult secondSprintToday = handler.handle(
                new GetTodayDailyCheckinQuery(project.getId(), secondSprint.getId()));
        assertThat(secondSprintToday.required()).isTrue();
        assertThat(secondSprintToday.sprintId()).isEqualTo(secondSprint.getId());

        // Missing project / missing sprint
        UUID missingProjectId = UUID.randomUUID();
        when(projectRepository.findDetailByIdAndUserId(missingProjectId, user.getId()))
                .thenReturn(Optional.empty());
        assertThatThrownBy(() -> handler.handle(new GetTodayDailyCheckinQuery(missingProjectId, activeSprint.getId())))
                .isInstanceOf(ProjectNotFoundException.class);

        UUID missingSprintId = UUID.randomUUID();
        when(sprintRepository.findByIdAndProjectId(missingSprintId, project.getId()))
                .thenReturn(Optional.empty());
        assertThatThrownBy(() -> handler.handle(new GetTodayDailyCheckinQuery(project.getId(), missingSprintId)))
                .isInstanceOf(SprintNotFoundException.class);
    }

    @Test
    void complete_logsTaskUpdatesAndHandlesAcknowledgedAndReasonRules() {
        var handler = new CompleteDailyCheckinCommandHandler(
                currentUserService, userRepository, projectRepository, sprintRepository,
                dailyCheckinRepository, taskRepository, worklogRepository, FIXED_CLOCK);

        Task task = buildTask("SCRUM-1", "Task 1", user);
        when(dailyCheckinRepository.existsByUserIdAndSprintIdAndCheckinDate(
                user.getId(), activeSprint.getId(), CHECKIN_DATE)).thenReturn(false);
        when(worklogRepository.findByAssigneeIdAndSprintIdAndLogDate(
                user.getId(), activeSprint.getId(), TARGET_DATE)).thenReturn(List.of());
        when(taskRepository.findActiveById(task.getId())).thenReturn(Optional.of(task));
        when(taskRepository.findActiveAssignedToUserInSprint(user.getId(), activeSprint.getId()))
                .thenReturn(List.of(task));

        // 1. LOGGED via taskUpdates
        DailyCheckinResult logged = handler.handle(new CompleteDailyCheckinCommand(
                project.getId(),
                activeSprint.getId(),
                List.of(new CompleteDailyCheckinCommand.TaskUpdateItem(
                        task.getId(), TaskStatus.INPROGRESS, new BigDecimal("1.50"), null, "Progress")),
                null, null));
        assertThat(logged.status()).isEqualTo("LOGGED");
        assertThat(logged.sprintId()).isEqualTo(activeSprint.getId());
        assertThat(task.getStatus()).isEqualTo(TaskStatus.INPROGRESS);
        verify(worklogRepository).save(argThat(w ->
                w.getLogDate().equals(TARGET_DATE) && w.getTimeHours().compareTo(new BigDecimal("1.50")) == 0));

        // 1b. LOGGED via taskUpdates with logDate = CHECKIN_DATE
        DailyCheckinResult loggedToday = handler.handle(new CompleteDailyCheckinCommand(
                project.getId(),
                activeSprint.getId(),
                List.of(new CompleteDailyCheckinCommand.TaskUpdateItem(
                        task.getId(), TaskStatus.DONE, new BigDecimal("2.00"), CHECKIN_DATE, "Today log")),
                null, null));
        assertThat(loggedToday.status()).isEqualTo("LOGGED");

        // 2. ACKNOWLEDGED when no assigned tasks and no worklogs
        when(taskRepository.findActiveAssignedToUserInSprint(user.getId(), activeSprint.getId()))
                .thenReturn(List.of());
        DailyCheckinResult ack = handler.handle(new CompleteDailyCheckinCommand(
                project.getId(), activeSprint.getId(), List.of(), null, null));
        assertThat(ack.status()).isEqualTo("ACKNOWLEDGED");

        // 3. NO_WORKLOG_REASON required when assignedTasks > 0 and totalLoggedHours == 0
        when(taskRepository.findActiveAssignedToUserInSprint(user.getId(), activeSprint.getId()))
                .thenReturn(List.of(task));
        assertThatThrownBy(() -> handler.handle(new CompleteDailyCheckinCommand(
                project.getId(), activeSprint.getId(), List.of(), null, null)))
                .isInstanceOf(DailyCheckinReasonRequiredException.class);

        assertThatThrownBy(() -> handler.handle(new CompleteDailyCheckinCommand(
                project.getId(), activeSprint.getId(), List.of(), NoWorklogReason.OTHER, "   ")))
                .isInstanceOf(FieldValidationException.class);

        DailyCheckinResult reasoned = handler.handle(new CompleteDailyCheckinCommand(
                project.getId(), activeSprint.getId(), List.of(), NoWorklogReason.OTHER, "All-day workshop"));
        assertThat(reasoned.status()).isEqualTo("NO_WORKLOG_REASON");
        assertThat(reasoned.noWorklogReason()).isEqualTo("OTHER");
        assertThat(reasoned.customReason()).isEqualTo("All-day workshop");
    }

    @Test
    void complete_rejectsDuplicateFutureDateAndUnauthorizedOrWrongSprintTask() {
        var handler = new CompleteDailyCheckinCommandHandler(
                currentUserService, userRepository, projectRepository, sprintRepository,
                dailyCheckinRepository, taskRepository, worklogRepository, FIXED_CLOCK);

        when(dailyCheckinRepository.existsByUserIdAndSprintIdAndCheckinDate(
                user.getId(), activeSprint.getId(), CHECKIN_DATE)).thenReturn(true);
        assertThatThrownBy(() -> handler.handle(new CompleteDailyCheckinCommand(
                project.getId(), activeSprint.getId(), List.of(), null, null)))
                .isInstanceOf(DailyCheckinAlreadyCompletedException.class);

        when(dailyCheckinRepository.existsByUserIdAndSprintIdAndCheckinDate(
                user.getId(), activeSprint.getId(), CHECKIN_DATE)).thenReturn(false);
        assertThatThrownBy(() -> handler.handle(new CompleteDailyCheckinCommand(
                project.getId(),
                activeSprint.getId(),
                List.of(new CompleteDailyCheckinCommand.TaskUpdateItem(
                        UUID.randomUUID(), null, new BigDecimal("1.0"), CHECKIN_DATE.plusDays(1), null)),
                null, null)))
                .isInstanceOf(FieldValidationException.class);

        UUID missingTaskId = UUID.randomUUID();
        when(taskRepository.findActiveById(missingTaskId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> handler.handle(new CompleteDailyCheckinCommand(
                project.getId(),
                activeSprint.getId(),
                List.of(new CompleteDailyCheckinCommand.TaskUpdateItem(
                        missingTaskId, TaskStatus.DONE, null, null, null)),
                null, null)))
                .isInstanceOf(TaskNotFoundException.class);

        User otherUser = new User("Other", "other@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        Task otherTask = buildTask("SCRUM-9", "Other Task", otherUser);
        when(taskRepository.findActiveById(otherTask.getId())).thenReturn(Optional.of(otherTask));
        assertThatThrownBy(() -> handler.handle(new CompleteDailyCheckinCommand(
                project.getId(),
                activeSprint.getId(),
                List.of(new CompleteDailyCheckinCommand.TaskUpdateItem(
                        otherTask.getId(), TaskStatus.DONE, null, null, null)),
                null, null)))
                .isInstanceOf(DailyCheckinTaskForbiddenException.class);

        // Task in a different active sprint -> TaskNotFoundException
        Sprint anotherSprint = new Sprint();
        anotherSprint.setProject(project);
        anotherSprint.setStatus(SprintStatus.ACTIVE);
        Pbi otherSprintPbi = new Pbi();
        otherSprintPbi.setBacklog(pbi.getBacklog());
        otherSprintPbi.setSprint(anotherSprint);
        Task otherSprintTask = buildTask("SCRUM-12", "Other Sprint Task", user);
        otherSprintTask.setPbi(otherSprintPbi);
        when(taskRepository.findActiveById(otherSprintTask.getId())).thenReturn(Optional.of(otherSprintTask));
        assertThatThrownBy(() -> handler.handle(new CompleteDailyCheckinCommand(
                project.getId(),
                activeSprint.getId(),
                List.of(new CompleteDailyCheckinCommand.TaskUpdateItem(
                        otherSprintTask.getId(), TaskStatus.DONE, null, null, null)),
                null, null)))
                .isInstanceOf(TaskNotFoundException.class);

        // Missing sprint
        UUID missingSprintId = UUID.randomUUID();
        when(sprintRepository.findByIdAndProjectId(missingSprintId, project.getId()))
                .thenReturn(Optional.empty());
        assertThatThrownBy(() -> handler.handle(new CompleteDailyCheckinCommand(
                project.getId(), missingSprintId, List.of(), null, null)))
                .isInstanceOf(SprintNotFoundException.class);
    }

    private Task buildTask(String code, String title, User assignee) {
        Task task = new Task();
        task.setPbi(pbi);
        task.setCreatedBy(user);
        task.setAssignee(assignee);
        task.setCode(code);
        task.setTitle(title);
        task.setStatus(TaskStatus.TODO);
        task.setPriority(TaskPriority.MEDIUM);
        return task;
    }
}
