package com.scrumify.scrumify.application.scrum.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.JwtClaim;
import com.scrumify.scrumify.application.scrum.command.createchecklist.CreateChecklistCommand;
import com.scrumify.scrumify.application.scrum.command.createchecklist.CreateChecklistCommandHandler;
import com.scrumify.scrumify.application.scrum.command.createcomment.CreateCommentCommand;
import com.scrumify.scrumify.application.scrum.command.createcomment.CreateCommentCommandHandler;
import com.scrumify.scrumify.application.scrum.command.createpbicomment.CreatePbiCommentCommand;
import com.scrumify.scrumify.application.scrum.command.createpbicomment.CreatePbiCommentCommandHandler;
import com.scrumify.scrumify.application.scrum.command.createworklog.CreateWorklogCommand;
import com.scrumify.scrumify.application.scrum.command.createworklog.CreateWorklogCommandHandler;
import com.scrumify.scrumify.application.scrum.command.deletechecklist.DeleteChecklistCommandHandler;
import com.scrumify.scrumify.application.scrum.command.deletecomment.DeleteCommentCommandHandler;
import com.scrumify.scrumify.application.scrum.command.deleteworklog.DeleteWorklogCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updatechecklist.UpdateChecklistCommand;
import com.scrumify.scrumify.application.scrum.command.updatechecklist.UpdateChecklistCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updatecomment.UpdateCommentCommand;
import com.scrumify.scrumify.application.scrum.command.updatecomment.UpdateCommentCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updateworklog.UpdateWorklogCommand;
import com.scrumify.scrumify.application.scrum.command.updateworklog.UpdateWorklogCommandHandler;
import com.scrumify.scrumify.application.scrum.repository.ChecklistRepository;
import com.scrumify.scrumify.application.scrum.repository.CommentRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.application.scrum.repository.WorklogRepository;
import com.scrumify.scrumify.domain.entity.backlog.Backlog;
import com.scrumify.scrumify.domain.entity.checklist.Checklist;
import com.scrumify.scrumify.domain.entity.comment.Comment;
import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.pbi.PbiPriority;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.task.Task;
import com.scrumify.scrumify.domain.entity.task.TaskPriority;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.user.UserRole;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.entity.worklog.Worklog;
import com.scrumify.scrumify.domain.exception.PbiLockedException;
import com.scrumify.scrumify.domain.exception.SprintCompletedException;

class LockedPbiChildMutationsTests {

    private CurrentUserService currentUserService;
    private MemberRepository memberRepository;
    private TaskRepository taskRepository;
    private PbiRepository pbiRepository;
    private ChecklistRepository checklistRepository;
    private WorklogRepository worklogRepository;
    private CommentRepository commentRepository;
    private UserRepository userRepository;

    private User user;
    private Pbi lockedPbi;
    private Task task;
    private Checklist checklist;
    private Worklog worklog;
    private Comment taskComment;
    private Comment pbiComment;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        memberRepository = mock(MemberRepository.class);
        taskRepository = mock(TaskRepository.class);
        pbiRepository = mock(PbiRepository.class);
        checklistRepository = mock(ChecklistRepository.class);
        worklogRepository = mock(WorklogRepository.class);
        commentRepository = mock(CommentRepository.class);
        userRepository = mock(UserRepository.class);

        user = new User("Alex", "alex@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        Project project = new Project(user, "Scrumify", "SCRUM", "desc");
        Backlog backlog = new Backlog();
        backlog.setProject(project);

        lockedPbi = new Pbi();
        lockedPbi.setBacklog(backlog);
        lockedPbi.setCreatedBy(user);
        lockedPbi.setCode("SCRUM-1");
        lockedPbi.setTitle("Locked PBI");
        lockedPbi.setStatus(PbiStatus.DONE);
        lockedPbi.setPriority(PbiPriority.HIGH);
        lockedPbi.setLockedAt(Instant.now());

        task = new Task();
        task.setPbi(lockedPbi);
        task.setCreatedBy(user);
        task.setCode("SCRUM-2");
        task.setTitle("Task");
        task.setStatus(TaskStatus.DONE);
        task.setPriority(TaskPriority.MEDIUM);

        checklist = new Checklist();
        checklist.setTask(task);
        checklist.setName("Step 1");

        worklog = new Worklog();
        worklog.setTask(task);
        worklog.setAssignee(user);
        worklog.setTimeHours(new BigDecimal("1.00"));
        worklog.setLogDate(LocalDate.of(2026, 12, 16));

        taskComment = new Comment();
        taskComment.setTask(task);
        taskComment.setUser(user);
        taskComment.setContent("Task note");

        pbiComment = new Comment();
        pbiComment.setPbi(lockedPbi);
        pbiComment.setUser(user);
        pbiComment.setContent("PBI note");

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(user.getId(), user.getFullName(), user.getEmail(), "MEMBER"));
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(memberRepository.existsByProjectIdAndUserId(project.getId(), user.getId())).thenReturn(true);
        when(taskRepository.findActiveById(task.getId())).thenReturn(Optional.of(task));
        when(pbiRepository.findActiveById(lockedPbi.getId())).thenReturn(Optional.of(lockedPbi));
        when(checklistRepository.findById(checklist.getId())).thenReturn(Optional.of(checklist));
        when(worklogRepository.findById(worklog.getId())).thenReturn(Optional.of(worklog));
        when(commentRepository.findById(taskComment.getId())).thenReturn(Optional.of(taskComment));
        when(commentRepository.findById(pbiComment.getId())).thenReturn(Optional.of(pbiComment));
    }

    @Test
    void sprintCompletedException_usesScrumSprintCompletedCode() {
        var ex = new SprintCompletedException();
        assertThat(ex.getCode()).isEqualTo("scrum.sprint.completed");
    }

    @Test
    void checklistWorklogAndCommentMutations_rejectLockedPbiWith422() {
        var createChecklist = new CreateChecklistCommandHandler(
                currentUserService, taskRepository, memberRepository, checklistRepository);
        assertThatThrownBy(() -> createChecklist.handle(new CreateChecklistCommand(task.getId(), "New")))
                .isInstanceOf(PbiLockedException.class);

        var updateChecklist = new UpdateChecklistCommandHandler(
                currentUserService, checklistRepository, memberRepository);
        assertThatThrownBy(() -> updateChecklist.handle(
                new UpdateChecklistCommand(checklist.getId(), true, "Edited", false, null)))
                .isInstanceOf(PbiLockedException.class);

        var deleteChecklist = new DeleteChecklistCommandHandler(
                currentUserService, checklistRepository, memberRepository);
        assertThatThrownBy(() -> deleteChecklist.handle(checklist.getId()))
                .isInstanceOf(PbiLockedException.class);

        var createWorklog = new CreateWorklogCommandHandler(
                currentUserService, taskRepository, memberRepository, userRepository, worklogRepository);
        assertThatThrownBy(() -> createWorklog.handle(new CreateWorklogCommand(
                task.getId(), user.getId(), new BigDecimal("1.0"), LocalDate.of(2026, 12, 16), null)))
                .isInstanceOf(PbiLockedException.class);

        var updateWorklog = new UpdateWorklogCommandHandler(
                currentUserService, worklogRepository, memberRepository, userRepository);
        assertThatThrownBy(() -> updateWorklog.handle(new UpdateWorklogCommand(
                worklog.getId(), false, null, true, new BigDecimal("2.0"), false, null, false, null)))
                .isInstanceOf(PbiLockedException.class);

        var deleteWorklog = new DeleteWorklogCommandHandler(
                currentUserService, worklogRepository, memberRepository);
        assertThatThrownBy(() -> deleteWorklog.handle(worklog.getId()))
                .isInstanceOf(PbiLockedException.class);

        var createTaskComment = new CreateCommentCommandHandler(
                currentUserService, userRepository, taskRepository, memberRepository, commentRepository);
        assertThatThrownBy(() -> createTaskComment.handle(new CreateCommentCommand(task.getId(), "Hi")))
                .isInstanceOf(PbiLockedException.class);

        var createPbiComment = new CreatePbiCommentCommandHandler(
                currentUserService, userRepository, pbiRepository, memberRepository, commentRepository);
        assertThatThrownBy(() -> createPbiComment.handle(new CreatePbiCommentCommand(lockedPbi.getId(), "Hi")))
                .isInstanceOf(PbiLockedException.class);

        var updateComment = new UpdateCommentCommandHandler(
                currentUserService, commentRepository, memberRepository);
        assertThatThrownBy(() -> updateComment.handle(new UpdateCommentCommand(taskComment.getId(), "Edit")))
                .isInstanceOf(PbiLockedException.class);
        assertThatThrownBy(() -> updateComment.handle(new UpdateCommentCommand(pbiComment.getId(), "Edit")))
                .isInstanceOf(PbiLockedException.class);

        var deleteComment = new DeleteCommentCommandHandler(
                currentUserService, commentRepository, memberRepository);
        assertThatThrownBy(() -> deleteComment.handle(taskComment.getId()))
                .isInstanceOf(PbiLockedException.class);
        assertThatThrownBy(() -> deleteComment.handle(pbiComment.getId()))
                .isInstanceOf(PbiLockedException.class);
    }
}
