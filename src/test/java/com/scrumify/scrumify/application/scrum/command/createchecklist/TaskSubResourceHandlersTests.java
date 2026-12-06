package com.scrumify.scrumify.application.scrum.command.createchecklist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.JwtClaim;
import com.scrumify.scrumify.application.scrum.command.createcomment.CreateCommentCommand;
import com.scrumify.scrumify.application.scrum.command.createcomment.CreateCommentCommandHandler;
import com.scrumify.scrumify.application.scrum.command.createpbicomment.CreatePbiCommentCommand;
import com.scrumify.scrumify.application.scrum.command.createpbicomment.CreatePbiCommentCommandHandler;
import com.scrumify.scrumify.application.scrum.command.createworklog.CreateWorklogCommand;
import com.scrumify.scrumify.application.scrum.command.createworklog.CreateWorklogCommandHandler;
import com.scrumify.scrumify.application.scrum.command.deletecomment.DeleteCommentCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updatechecklist.UpdateChecklistCommand;
import com.scrumify.scrumify.application.scrum.command.updatechecklist.UpdateChecklistCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updatecomment.UpdateCommentCommand;
import com.scrumify.scrumify.application.scrum.command.updatecomment.UpdateCommentCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updateworklog.UpdateWorklogCommand;
import com.scrumify.scrumify.application.scrum.command.updateworklog.UpdateWorklogCommandHandler;
import com.scrumify.scrumify.application.scrum.query.listpbicomment.ListPbiCommentQueryHandler;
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
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.task.Task;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.user.UserRole;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.entity.worklog.Worklog;
import com.scrumify.scrumify.domain.exception.CommentForbiddenException;

class TaskSubResourceHandlersTests {

    private CurrentUserService currentUserService;
    private UserRepository userRepository;
    private TaskRepository taskRepository;
    private MemberRepository memberRepository;
    private ChecklistRepository checklistRepository;
    private CommentRepository commentRepository;
    private WorklogRepository worklogRepository;

    private User author;
    private User otherMember;
    private Project project;
    private Pbi pbi;
    private Task task;
    private PbiRepository pbiRepository;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        userRepository = mock(UserRepository.class);
        taskRepository = mock(TaskRepository.class);
        memberRepository = mock(MemberRepository.class);
        checklistRepository = mock(ChecklistRepository.class);
        commentRepository = mock(CommentRepository.class);
        worklogRepository = mock(WorklogRepository.class);

        author = new User("Author", "author@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        otherMember = new User("Other", "other@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        project = new Project(author, "Scrumify", "SCRUM", "desc");
        Backlog backlog = new Backlog();
        backlog.setProject(project);
        pbi = new Pbi();
        pbi.setBacklog(backlog);
        task = new Task();
        task.setPbi(pbi);
        pbiRepository = mock(PbiRepository.class);

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(author.getId(), author.getFullName(), author.getEmail(), "MEMBER"));
        when(userRepository.findById(author.getId())).thenReturn(Optional.of(author));
        when(pbiRepository.findActiveById(pbi.getId())).thenReturn(Optional.of(pbi));
        when(taskRepository.findActiveById(task.getId())).thenReturn(Optional.of(task));
        when(memberRepository.existsByProjectIdAndUserId(project.getId(), author.getId())).thenReturn(true);
        when(memberRepository.existsByProjectIdAndUserId(project.getId(), otherMember.getId())).thenReturn(true);
    }

    @Test
    void checklist_createAndUpdate() {
        var createHandler = new CreateChecklistCommandHandler(
                currentUserService, taskRepository, memberRepository, checklistRepository);
        when(checklistRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ChecklistResult created = createHandler.handle(new CreateChecklistCommand(task.getId(), "  Write tests  "));
        assertThat(created.name()).isEqualTo("Write tests");
        assertThat(created.isDone()).isFalse();

        Checklist entity = new Checklist();
        entity.setTask(task);
        entity.setName("Write tests");
        when(checklistRepository.findById(entity.getId())).thenReturn(Optional.of(entity));

        var updateHandler = new UpdateChecklistCommandHandler(
                currentUserService, checklistRepository, memberRepository);
        ChecklistResult updated = updateHandler.handle(
                new UpdateChecklistCommand(entity.getId(), false, null, true, true));
        assertThat(updated.isDone()).isTrue();
    }

    @Test
    void comment_authorOnlyUpdateAndDelete() {
        var createHandler = new CreateCommentCommandHandler(
                currentUserService, userRepository, taskRepository, memberRepository, commentRepository);
        when(commentRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var created = createHandler.handle(new CreateCommentCommand(task.getId(), "Hello"));
        assertThat(created.content()).isEqualTo("Hello");
        assertThat(created.userName()).isEqualTo("Author");

        Comment foreignComment = new Comment();
        foreignComment.setUser(otherMember);
        foreignComment.setTask(task);
        foreignComment.setContent("Other's comment");
        when(commentRepository.findById(foreignComment.getId())).thenReturn(Optional.of(foreignComment));

        var updateHandler = new UpdateCommentCommandHandler(
                currentUserService, commentRepository, memberRepository);
        assertThatThrownBy(() -> updateHandler.handle(
                new UpdateCommentCommand(foreignComment.getId(), "Hijack")))
                .isInstanceOf(CommentForbiddenException.class);

        var deleteHandler = new DeleteCommentCommandHandler(
                currentUserService, commentRepository, memberRepository);
        assertThatThrownBy(() -> deleteHandler.handle(foreignComment.getId()))
                .isInstanceOf(CommentForbiddenException.class);
    }

    @Test
    void pbiComment_createListAndUpdate() {
        var createPbiHandler = new CreatePbiCommentCommandHandler(
                currentUserService, userRepository, pbiRepository, memberRepository, commentRepository);
        when(commentRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var created = createPbiHandler.handle(new CreatePbiCommentCommand(pbi.getId(), "PBI note"));
        assertThat(created.pbiId()).isEqualTo(pbi.getId());
        assertThat(created.taskId()).isNull();
        assertThat(created.content()).isEqualTo("PBI note");

        Comment pbiComment = new Comment();
        pbiComment.setUser(author);
        pbiComment.setPbi(pbi);
        pbiComment.setContent("PBI note");
        when(commentRepository.findByPbiIdOrderByCreatedAtAsc(pbi.getId())).thenReturn(java.util.List.of(pbiComment));
        when(commentRepository.findById(pbiComment.getId())).thenReturn(Optional.of(pbiComment));

        var listHandler = new ListPbiCommentQueryHandler(
                currentUserService, pbiRepository, memberRepository, commentRepository);
        assertThat(listHandler.handle(pbi.getId())).hasSize(1);

        var updateHandler = new UpdateCommentCommandHandler(
                currentUserService, commentRepository, memberRepository);
        var updated = updateHandler.handle(new UpdateCommentCommand(pbiComment.getId(), "Updated PBI note"));
        assertThat(updated.content()).isEqualTo("Updated PBI note");
        assertThat(updated.pbiId()).isEqualTo(pbi.getId());
    }

    @Test
    void worklog_createValidatesMemberAndSaves() {
        var createHandler = new CreateWorklogCommandHandler(
                currentUserService, taskRepository, memberRepository, userRepository, worklogRepository);
        when(worklogRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        LocalDate logDate = LocalDate.of(2026, 12, 7);
        var result = createHandler.handle(new CreateWorklogCommand(
                task.getId(), author.getId(), new BigDecimal("2.50"), logDate, "Implemented endpoints"));

        assertThat(result.timeHours()).isEqualByComparingTo("2.50");
        assertThat(result.logDate()).isEqualTo(logDate);
        assertThat(result.assigneeId()).isEqualTo(author.getId());
        verify(worklogRepository).save(any());

        Worklog existing = new Worklog();
        existing.setTask(task);
        existing.setAssignee(author);
        existing.setTimeHours(new BigDecimal("1.00"));
        existing.setLogDate(logDate);
        when(worklogRepository.findById(existing.getId())).thenReturn(Optional.of(existing));

        var updateHandler = new UpdateWorklogCommandHandler(
                currentUserService, worklogRepository, memberRepository, userRepository);
        LocalDate updatedDate = LocalDate.of(2026, 12, 8);
        var updated = updateHandler.handle(new UpdateWorklogCommand(
                existing.getId(), false, null, false, null, true, updatedDate, false, null));
        assertThat(updated.logDate()).isEqualTo(updatedDate);
        assertThat(updated.timeHours()).isEqualByComparingTo("1.00");
    }
}
