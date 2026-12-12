package com.scrumify.scrumify.application.scrum.query.detailpbi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.JwtClaim;
import com.scrumify.scrumify.application.scrum.repository.CommentRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiLinkRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.TaskRepository;
import com.scrumify.scrumify.application.scrum.repository.WorklogRepository;
import com.scrumify.scrumify.domain.entity.backlog.Backlog;
import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.pbi.PbiLink;
import com.scrumify.scrumify.domain.entity.pbi.PbiPriority;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.task.Task;
import com.scrumify.scrumify.domain.entity.task.TaskPriority;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.user.UserRole;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;

class DetailPbiQueryHandlerTests {

    private CurrentUserService currentUserService;
    private PbiRepository pbiRepository;
    private ProjectRepository projectRepository;
    private TaskRepository taskRepository;
    private CommentRepository commentRepository;
    private WorklogRepository worklogRepository;
    private PbiLinkRepository pbiLinkRepository;
    private DetailPbiQueryHandler handler;

    private User user;
    private Project project;
    private Backlog backlog;
    private Pbi pbi;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        pbiRepository = mock(PbiRepository.class);
        projectRepository = mock(ProjectRepository.class);
        taskRepository = mock(TaskRepository.class);
        commentRepository = mock(CommentRepository.class);
        worklogRepository = mock(WorklogRepository.class);
        pbiLinkRepository = mock(PbiLinkRepository.class);
        handler = new DetailPbiQueryHandler(
                currentUserService, pbiRepository, projectRepository,
                taskRepository, commentRepository, worklogRepository, pbiLinkRepository);

        user = new User("Alex", "alex@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        project = new Project(user, "Scrumify", "SCRUM", "desc");
        backlog = new Backlog();
        backlog.setProject(project);
        pbi = new Pbi();
        pbi.setBacklog(backlog);
        pbi.setCreatedBy(user);
        pbi.setCode("SCRUM-1");
        pbi.setTitle("PBI 1");
        pbi.setStatus(PbiStatus.INPROGRESS);
        pbi.setPriority(PbiPriority.HIGHEST);

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(user.getId(), user.getFullName(), user.getEmail(), "MEMBER"));
    }

    @Test
    void handle_returnsPbiDetailWithOrderedTasks() {
        Task task = new Task();
        task.setPbi(pbi);
        task.setCode("SCRUM-2");
        task.setTitle("Fix bug");
        task.setStatus(TaskStatus.TODO);
        task.setPriority(TaskPriority.HIGH);
        task.setAssignee(user);
        task.setCreatedBy(user);

        when(pbiRepository.findActiveById(pbi.getId())).thenReturn(Optional.of(pbi));
        when(projectRepository.findDetailByIdAndUserId(project.getId(), user.getId()))
                .thenReturn(Optional.of(project));
        when(taskRepository.findActiveByPbiIdOrderByCreatedAtAsc(pbi.getId())).thenReturn(List.of(task));
        when(worklogRepository.sumTimeHoursByTaskIdIn(List.of(task.getId())))
                .thenReturn(Map.of(task.getId(), new BigDecimal("2.50")));
        Pbi otherPbi = new Pbi();
        otherPbi.setBacklog(backlog);
        otherPbi.setCreatedBy(user);
        otherPbi.setCode("SCRUM-9");
        otherPbi.setTitle("Locked PBI");
        otherPbi.setStatus(PbiStatus.DONE);
        otherPbi.setPriority(PbiPriority.LOW);
        otherPbi.setLockedAt(java.time.Instant.now());

        PbiLink outgoing = new PbiLink();
        outgoing.setSourcePbi(pbi);
        outgoing.setTargetPbi(otherPbi);
        outgoing.setCreatedBy(user);

        PbiLink incoming = new PbiLink();
        incoming.setSourcePbi(otherPbi);
        incoming.setTargetPbi(pbi);
        incoming.setCreatedBy(user);

        when(commentRepository.findByPbiIdOrderByCreatedAtAsc(pbi.getId())).thenReturn(List.of());
        when(pbiLinkRepository.findByPbiIdOrderByCreatedAtDesc(pbi.getId()))
                .thenReturn(List.of(outgoing, incoming));

        PbiDetailResult result = handler.handle(new DetailPbiQuery(pbi.getId()));

        assertThat(result.linkedPbis()).hasSize(2);
        assertThat(result.linkedPbis().get(0).direction()).isEqualTo("OUTGOING");
        assertThat(result.linkedPbis().get(0).pbi().isLocked()).isTrue();
        assertThat(result.linkedPbis().get(1).direction()).isEqualTo("INCOMING");

        assertThat(result.pbi().id()).isEqualTo(pbi.getId());
        assertThat(result.pbi().createdBy().id()).isEqualTo(user.getId());
        assertThat(result.pbi().createdBy().name()).isEqualTo("Alex");
        assertThat(result.tasks()).hasSize(1);
        assertThat(result.comments()).isEmpty();
        assertThat(result.tasks().getFirst().title()).isEqualTo("Fix bug");
        assertThat(result.tasks().getFirst().loggedHours()).isEqualByComparingTo("2.50");
        assertThat(result.tasks().getFirst().assigneeName()).isEqualTo("Alex");
        assertThat(result.tasks().getFirst().createdBy().id()).isEqualTo(user.getId());
        assertThat(result.tasks().getFirst().createdBy().name()).isEqualTo("Alex");
    }

    @Test
    void handle_whenPbiMissingOrNotMember_throwsPbiNotFoundException() {
        UUID missingId = UUID.randomUUID();
        when(pbiRepository.findActiveById(missingId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new DetailPbiQuery(missingId)))
                .isInstanceOf(PbiNotFoundException.class);

        when(pbiRepository.findActiveById(pbi.getId())).thenReturn(Optional.of(pbi));
        when(projectRepository.findDetailByIdAndUserId(project.getId(), user.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new DetailPbiQuery(pbi.getId())))
                .isInstanceOf(PbiNotFoundException.class);
    }
}
