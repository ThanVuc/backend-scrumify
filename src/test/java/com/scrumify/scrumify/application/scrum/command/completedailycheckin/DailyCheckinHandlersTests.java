package com.scrumify.scrumify.application.scrum.command.completedailycheckin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.JwtClaim;
import com.scrumify.scrumify.application.scrum.query.gettodaydailycheckin.DailyCheckinTodayResult;
import com.scrumify.scrumify.application.scrum.query.gettodaydailycheckin.GetTodayDailyCheckinQueryHandler;
import com.scrumify.scrumify.application.scrum.repository.DailyCheckinRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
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
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;

class DailyCheckinHandlersTests {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-07T08:00:00Z"), ZoneOffset.UTC);
    private static final LocalDate CHECKIN_DATE = LocalDate.of(2026, 12, 7);
    private static final LocalDate TARGET_DATE = LocalDate.of(2026, 12, 6);

    private CurrentUserService currentUserService;
    private UserRepository userRepository;
    private DailyCheckinRepository dailyCheckinRepository;
    private TaskRepository taskRepository;
    private MemberRepository memberRepository;
    private WorklogRepository worklogRepository;

    private User user;
    private Project project;
    private Pbi pbi;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        userRepository = mock(UserRepository.class);
        dailyCheckinRepository = mock(DailyCheckinRepository.class);
        taskRepository = mock(TaskRepository.class);
        memberRepository = mock(MemberRepository.class);
        worklogRepository = mock(WorklogRepository.class);

        user = new User("Alex", "alex@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        project = new Project(user, "Scrumify", "SCRUM", "desc");
        Backlog backlog = new Backlog();
        backlog.setProject(project);
        Sprint activeSprint = new Sprint();
        activeSprint.setProject(project);
        activeSprint.setStatus(SprintStatus.ACTIVE);
        pbi = new Pbi();
        pbi.setBacklog(backlog);
        pbi.setSprint(activeSprint);

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(user.getId(), user.getFullName(), user.getEmail(), "MEMBER"));
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(memberRepository.existsByProjectIdAndUserId(project.getId(), user.getId())).thenReturn(true);
        when(dailyCheckinRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(taskRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(worklogRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void getToday_handlesAllScenariosAndOrdersTasks() {
        var handler = new GetTodayDailyCheckinQueryHandler(
                currentUserService, dailyCheckinRepository, taskRepository, worklogRepository, FIXED_CLOCK);

        // 1. NO_ASSIGNED_TASKS
        when(dailyCheckinRepository.findByUserIdAndCheckinDate(user.getId(), CHECKIN_DATE))
                .thenReturn(Optional.empty());
        when(taskRepository.findActiveAssignedToUser(user.getId())).thenReturn(List.of());
        when(worklogRepository.findByAssigneeIdAndLogDate(user.getId(), TARGET_DATE)).thenReturn(List.of());

        DailyCheckinTodayResult noTasks = handler.handle();
        assertThat(noTasks.required()).isTrue();
        assertThat(noTasks.scenario()).isEqualTo("NO_ASSIGNED_TASKS");
        assertThat(noTasks.checkinDate()).isEqualTo(CHECKIN_DATE);
        assertThat(noTasks.targetDate()).isEqualTo(TARGET_DATE);

        // 2. NO_WORKLOG
        Task t1 = buildTask("SCRUM-1", "Task 1", user);
        Task t2 = buildTask("SCRUM-2", "Task 2", user);
        when(taskRepository.findActiveAssignedToUser(user.getId())).thenReturn(List.of(t1, t2));

        DailyCheckinTodayResult noWorklog = handler.handle();
        assertThat(noWorklog.scenario()).isEqualTo("NO_WORKLOG");
        assertThat(noWorklog.summary().assignedTasksCount()).isEqualTo(2);
        assertThat(noWorklog.summary().loggedTasksCount()).isZero();

        // 3. PARTIAL_WORKLOG (t1 has worklog, so t2 with hasWorklog=false comes first)
        Worklog wl = new Worklog();
        wl.setTask(t1);
        wl.setAssignee(user);
        wl.setTimeHours(new BigDecimal("2.00"));
        wl.setLogDate(TARGET_DATE);
        when(worklogRepository.findByAssigneeIdAndLogDate(user.getId(), TARGET_DATE)).thenReturn(List.of(wl));

        DailyCheckinTodayResult partial = handler.handle();
        assertThat(partial.scenario()).isEqualTo("PARTIAL_WORKLOG");
        assertThat(partial.summary().loggedTasksCount()).isEqualTo(1);
        assertThat(partial.summary().totalLoggedHours()).isEqualByComparingTo("2.00");
        assertThat(partial.assignedTasks().get(0).id()).isEqualTo(t2.getId());
        assertThat(partial.assignedTasks().get(1).id()).isEqualTo(t1.getId());

        // 4. COMPLETED
        DailyCheckin existing = new DailyCheckin();
        existing.setUser(user);
        existing.setCheckinDate(CHECKIN_DATE);
        existing.setTargetDate(TARGET_DATE);
        existing.setStatus(DailyCheckinStatus.LOGGED);
        existing.setCompletedAt(Instant.now(FIXED_CLOCK));
        when(dailyCheckinRepository.findByUserIdAndCheckinDate(user.getId(), CHECKIN_DATE))
                .thenReturn(Optional.of(existing));

        DailyCheckinTodayResult completed = handler.handle();
        assertThat(completed.required()).isFalse();
        assertThat(completed.scenario()).isEqualTo("COMPLETED");
        assertThat(completed.checkin()).isNotNull();
    }

    @Test
    void complete_logsTaskUpdatesAndHandlesAcknowledgedAndReasonRules() {
        var handler = new CompleteDailyCheckinCommandHandler(
                currentUserService, userRepository, dailyCheckinRepository,
                taskRepository, memberRepository, worklogRepository, FIXED_CLOCK);

        Task task = buildTask("SCRUM-1", "Task 1", user);
        when(dailyCheckinRepository.existsByUserIdAndCheckinDate(user.getId(), CHECKIN_DATE)).thenReturn(false);
        when(worklogRepository.findByAssigneeIdAndLogDate(user.getId(), TARGET_DATE)).thenReturn(List.of());
        when(taskRepository.findActiveById(task.getId())).thenReturn(Optional.of(task));
        when(taskRepository.findActiveAssignedToUser(user.getId())).thenReturn(List.of(task));

        // 1. LOGGED via taskUpdates
        DailyCheckinResult logged = handler.handle(new CompleteDailyCheckinCommand(
                List.of(new CompleteDailyCheckinCommand.TaskUpdateItem(
                        task.getId(), TaskStatus.INPROGRESS, new BigDecimal("1.50"), null, "Progress")),
                null, null));
        assertThat(logged.status()).isEqualTo("LOGGED");
        assertThat(task.getStatus()).isEqualTo(TaskStatus.INPROGRESS);
        verify(worklogRepository).save(org.mockito.ArgumentMatchers.argThat(w ->
                w.getLogDate().equals(TARGET_DATE) && w.getTimeHours().compareTo(new BigDecimal("1.50")) == 0));

        // 2. ACKNOWLEDGED when no assigned tasks and no worklogs
        when(taskRepository.findActiveAssignedToUser(user.getId())).thenReturn(List.of());
        DailyCheckinResult ack = handler.handle(new CompleteDailyCheckinCommand(List.of(), null, null));
        assertThat(ack.status()).isEqualTo("ACKNOWLEDGED");

        // 3. NO_WORKLOG_REASON required when assignedTasks > 0 and totalLoggedHours == 0
        when(taskRepository.findActiveAssignedToUser(user.getId())).thenReturn(List.of(task));
        assertThatThrownBy(() -> handler.handle(new CompleteDailyCheckinCommand(List.of(), null, null)))
                .isInstanceOf(DailyCheckinReasonRequiredException.class);

        assertThatThrownBy(() -> handler.handle(new CompleteDailyCheckinCommand(
                List.of(), NoWorklogReason.OTHER, "   ")))
                .isInstanceOf(FieldValidationException.class);

        DailyCheckinResult reasoned = handler.handle(new CompleteDailyCheckinCommand(
                List.of(), NoWorklogReason.OTHER, "All-day workshop"));
        assertThat(reasoned.status()).isEqualTo("NO_WORKLOG_REASON");
        assertThat(reasoned.noWorklogReason()).isEqualTo("OTHER");
        assertThat(reasoned.customReason()).isEqualTo("All-day workshop");
    }

    @Test
    void complete_rejectsDuplicateFutureDateAndUnauthorizedTask() {
        var handler = new CompleteDailyCheckinCommandHandler(
                currentUserService, userRepository, dailyCheckinRepository,
                taskRepository, memberRepository, worklogRepository, FIXED_CLOCK);

        when(dailyCheckinRepository.existsByUserIdAndCheckinDate(user.getId(), CHECKIN_DATE)).thenReturn(true);
        assertThatThrownBy(() -> handler.handle(new CompleteDailyCheckinCommand(List.of(), null, null)))
                .isInstanceOf(DailyCheckinAlreadyCompletedException.class);

        when(dailyCheckinRepository.existsByUserIdAndCheckinDate(user.getId(), CHECKIN_DATE)).thenReturn(false);
        assertThatThrownBy(() -> handler.handle(new CompleteDailyCheckinCommand(
                List.of(new CompleteDailyCheckinCommand.TaskUpdateItem(
                        UUID.randomUUID(), null, new BigDecimal("1.0"), CHECKIN_DATE.plusDays(1), null)),
                null, null)))
                .isInstanceOf(FieldValidationException.class);

        UUID missingTaskId = UUID.randomUUID();
        when(taskRepository.findActiveById(missingTaskId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> handler.handle(new CompleteDailyCheckinCommand(
                List.of(new CompleteDailyCheckinCommand.TaskUpdateItem(
                        missingTaskId, TaskStatus.DONE, null, null, null)),
                null, null)))
                .isInstanceOf(TaskNotFoundException.class);

        User otherUser = new User("Other", "other@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        Task otherTask = buildTask("SCRUM-9", "Other Task", otherUser);
        when(taskRepository.findActiveById(otherTask.getId())).thenReturn(Optional.of(otherTask));
        assertThatThrownBy(() -> handler.handle(new CompleteDailyCheckinCommand(
                List.of(new CompleteDailyCheckinCommand.TaskUpdateItem(
                        otherTask.getId(), TaskStatus.DONE, null, null, null)),
                null, null)))
                .isInstanceOf(DailyCheckinTaskForbiddenException.class);

        Pbi backlogPbi = new Pbi();
        backlogPbi.setBacklog(pbi.getBacklog());
        Task backlogTask = buildTask("SCRUM-10", "Backlog Task", user);
        backlogTask.setPbi(backlogPbi);
        when(taskRepository.findActiveById(backlogTask.getId())).thenReturn(Optional.of(backlogTask));
        assertThatThrownBy(() -> handler.handle(new CompleteDailyCheckinCommand(
                List.of(new CompleteDailyCheckinCommand.TaskUpdateItem(
                        backlogTask.getId(), TaskStatus.DONE, null, null, null)),
                null, null)))
                .isInstanceOf(TaskNotFoundException.class);

        Sprint plannedSprint = new Sprint();
        plannedSprint.setProject(project);
        plannedSprint.setStatus(SprintStatus.PLANNED);
        Pbi plannedPbi = new Pbi();
        plannedPbi.setBacklog(pbi.getBacklog());
        plannedPbi.setSprint(plannedSprint);
        Task plannedTask = buildTask("SCRUM-11", "Planned Task", user);
        plannedTask.setPbi(plannedPbi);
        when(taskRepository.findActiveById(plannedTask.getId())).thenReturn(Optional.of(plannedTask));
        assertThatThrownBy(() -> handler.handle(new CompleteDailyCheckinCommand(
                List.of(new CompleteDailyCheckinCommand.TaskUpdateItem(
                        plannedTask.getId(), TaskStatus.DONE, null, null, null)),
                null, null)))
                .isInstanceOf(TaskNotFoundException.class);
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
