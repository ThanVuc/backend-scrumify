package com.scrumify.scrumify.application.scrum.command.createtask;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.JwtClaim;
import com.scrumify.scrumify.application.scrum.command.updatetask.UpdateTaskCommand;
import com.scrumify.scrumify.application.scrum.command.updatetask.UpdateTaskCommandHandler;
import com.scrumify.scrumify.application.scrum.query.detailpbi.TaskItemResult;
import com.scrumify.scrumify.application.scrum.query.detailtask.DetailTaskQuery;
import com.scrumify.scrumify.application.scrum.query.detailtask.DetailTaskQueryHandler;
import com.scrumify.scrumify.application.scrum.query.listtask.ListTaskQuery;
import com.scrumify.scrumify.application.scrum.query.listtask.ListTaskQueryHandler;
import com.scrumify.scrumify.application.scrum.repository.ChecklistRepository;
import com.scrumify.scrumify.application.scrum.repository.CommentRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.application.scrum.repository.WorklogRepository;
import com.scrumify.scrumify.domain.entity.backlog.Backlog;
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
import com.scrumify.scrumify.domain.exception.InvalidAssigneeException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.TaskNotFoundException;

class TaskHandlersTests {

    private CurrentUserService currentUserService;
    private UserRepository userRepository;
    private ProjectRepository projectRepository;
    private PbiRepository pbiRepository;
    private SprintRepository sprintRepository;
    private MemberRepository memberRepository;
    private TaskRepository taskRepository;
    private ChecklistRepository checklistRepository;
    private WorklogRepository worklogRepository;
    private CommentRepository commentRepository;

    private User creator;
    private Project project;
    private Pbi pbi;
    private Sprint sprint;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        userRepository = mock(UserRepository.class);
        projectRepository = mock(ProjectRepository.class);
        pbiRepository = mock(PbiRepository.class);
        sprintRepository = mock(SprintRepository.class);
        memberRepository = mock(MemberRepository.class);
        taskRepository = mock(TaskRepository.class);
        checklistRepository = mock(ChecklistRepository.class);
        worklogRepository = mock(WorklogRepository.class);
        commentRepository = mock(CommentRepository.class);

        creator = new User("Alex", "alex@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        project = new Project(creator, "Scrumify", "SCRUM", "desc");
        project.setNextIssueNumber(15);
        Backlog backlog = new Backlog();
        backlog.setProject(project);
        sprint = new Sprint();
        sprint.setProject(project);
        sprint.setName("Sprint 1");
        sprint.setStatus(SprintStatus.ACTIVE);
        pbi = new Pbi();
        pbi.setBacklog(backlog);
        pbi.setSprint(sprint);
        pbi.setCode("SCRUM-12");
        pbi.setTitle("Add board");

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(creator.getId(), creator.getFullName(), creator.getEmail(), "MEMBER"));
        when(userRepository.findById(creator.getId())).thenReturn(Optional.of(creator));
        when(projectRepository.findByIdAndUserIdForUpdate(project.getId(), creator.getId()))
                .thenReturn(Optional.of(project));
        when(memberRepository.existsByProjectIdAndUserId(project.getId(), creator.getId())).thenReturn(true);
        when(taskRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createTask_setsDefaultsAndSprintFromPbi() {
        var handler = new CreateTaskCommandHandler(
                currentUserService, userRepository, projectRepository, pbiRepository, memberRepository, taskRepository);
        when(pbiRepository.findActiveById(pbi.getId())).thenReturn(Optional.of(pbi));

        TaskItemResult result = handler.handle(new CreateTaskCommand(
                project.getId(), "Implement API", "Details", pbi.getId(), null, creator.getId(),
                null, null, TaskPriority.HIGH, new BigDecimal("4.50")));

        assertThat(result.code()).isEqualTo("SCRUM-15");
        assertThat(project.getNextIssueNumber()).isEqualTo(16);
        assertThat(result.title()).isEqualTo("Implement API");
        assertThat(result.status()).isEqualTo("TODO");
        assertThat(result.isDebt()).isFalse();
        assertThat(result.sprint().id()).isEqualTo(sprint.getId());
        assertThat(result.createdBy().id()).isEqualTo(creator.getId());
    }

    @Test
    void createTask_whenAssigneeNotProjectMember_throwsInvalidAssigneeException() {
        var handler = new CreateTaskCommandHandler(
                currentUserService, userRepository, projectRepository, pbiRepository, memberRepository, taskRepository);
        User outsider = new User("Outsider", "out@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        when(pbiRepository.findActiveById(pbi.getId())).thenReturn(Optional.of(pbi));
        when(userRepository.findById(outsider.getId())).thenReturn(Optional.of(outsider));
        when(memberRepository.existsByProjectIdAndUserId(project.getId(), outsider.getId())).thenReturn(false);

        assertThatThrownBy(() -> handler.handle(new CreateTaskCommand(
                project.getId(), "Task", null, pbi.getId(), false, outsider.getId(), null, null, TaskPriority.LOW, null)))
                .isInstanceOf(InvalidAssigneeException.class);
    }

    @Test
    void listAndDetailTask_returnExpectedResults() {
        Task task = new Task();
        task.setPbi(pbi);
        task.setCreatedBy(creator);
        task.setTitle("Task 1");
        task.setStatus(TaskStatus.INPROGRESS);
        task.setPriority(TaskPriority.MEDIUM);

        var listHandler = new ListTaskQueryHandler(
                currentUserService, projectRepository, pbiRepository, sprintRepository, taskRepository);
        when(projectRepository.findDetailByIdAndUserId(project.getId(), creator.getId()))
                .thenReturn(Optional.of(project));
        when(sprintRepository.findByIdAndProjectId(sprint.getId(), project.getId()))
                .thenReturn(Optional.of(sprint));
        when(taskRepository.findActiveForUser(
                creator.getId(), project.getId(), null, null, null, null, null, sprint.getId(), "board"))
                .thenReturn(List.of(task));

        List<TaskItemResult> listed = listHandler.handle(
                new ListTaskQuery(project.getId(), null, null, null, null, null, sprint.getId(), "board"));
        assertThat(listed).hasSize(1);

        var otherProjectId = java.util.UUID.randomUUID();
        when(projectRepository.findDetailByIdAndUserId(otherProjectId, creator.getId()))
                .thenReturn(Optional.empty());
        assertThatThrownBy(() -> listHandler.handle(
                new ListTaskQuery(otherProjectId, null, null, null, null, null, null, null)))
                .isInstanceOf(ProjectNotFoundException.class);

        var detailHandler = new DetailTaskQueryHandler(
                currentUserService, projectRepository, taskRepository,
                checklistRepository, worklogRepository, commentRepository);
        when(taskRepository.findActiveById(task.getId())).thenReturn(Optional.of(task));
        when(checklistRepository.findByTaskIdOrderByCreatedAtAsc(task.getId())).thenReturn(List.of());
        when(worklogRepository.findByTaskIdOrderByCreatedAtDesc(task.getId())).thenReturn(List.of());
        when(commentRepository.findByTaskIdOrderByCreatedAtAsc(task.getId())).thenReturn(List.of());

        var detail = detailHandler.handle(new DetailTaskQuery(project.getId(), task.getId()));
        assertThat(detail.task().id()).isEqualTo(task.getId());
        assertThat(detail.checklists()).isEmpty();
    }

    @Test
    void updateTask_archiveIdempotentAndArchivedRejectsNormalUpdatesWith404() {
        var handler = new UpdateTaskCommandHandler(
                currentUserService, projectRepository, taskRepository, memberRepository, pbiRepository, userRepository);
        Task task = new Task();
        task.setPbi(pbi);
        task.setCreatedBy(creator);
        task.setTitle("Task 1");
        task.setStatus(TaskStatus.TODO);
        task.setPriority(TaskPriority.LOW);
        task.setArchivedAt(Instant.parse("2026-12-01T00:00:00Z"));

        when(projectRepository.findDetailByIdAndUserId(project.getId(), creator.getId()))
                .thenReturn(Optional.of(project));
        when(taskRepository.findById(task.getId())).thenReturn(Optional.of(task));

        TaskItemResult archived = handler.handle(new UpdateTaskCommand(
                project.getId(), task.getId(), false, null, false, null, false, null, false, null,
                false, null, false, null, false, null, false, null, false, null, false, null, true));
        assertThat(archived.archivedAt()).isEqualTo(Instant.parse("2026-12-01T00:00:00Z"));
        verify(taskRepository, never()).save(any());

        assertThatThrownBy(() -> handler.handle(new UpdateTaskCommand(
                project.getId(), task.getId(), true, "Renamed", false, null, false, null, false, null,
                false, null, false, null, false, null, false, null, false, null, false, null, null)))
                .isInstanceOf(TaskNotFoundException.class);
    }
}
