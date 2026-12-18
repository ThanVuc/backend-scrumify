package com.scrumify.scrumify.application.scrum.command.updatepbi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.JwtClaim;
import com.scrumify.scrumify.application.scrum.query.listpbi.PbiResult;
import com.scrumify.scrumify.application.scrum.repository.EpicRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiLinkRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintPbiRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.domain.entity.backlog.Backlog;
import com.scrumify.scrumify.domain.entity.epic.Epic;
import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.pbi.PbiLink;
import com.scrumify.scrumify.domain.entity.pbi.PbiPriority;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.user.UserRole;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.exception.FieldValidationException;
import com.scrumify.scrumify.domain.exception.PbiLockedException;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;

class UpdatePbiCommandHandlerTests {

    private CurrentUserService currentUserService;
    private PbiRepository pbiRepository;
    private ProjectRepository projectRepository;
    private EpicRepository epicRepository;
    private SprintRepository sprintRepository;
    private SprintPbiRepository sprintPbiRepository;
    private PbiLinkRepository pbiLinkRepository;
    private UserRepository userRepository;
    private UpdatePbiCommandHandler handler;

    private User user;
    private Project project;
    private Backlog backlog;
    private Pbi pbi;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        pbiRepository = mock(PbiRepository.class);
        projectRepository = mock(ProjectRepository.class);
        epicRepository = mock(EpicRepository.class);
        sprintRepository = mock(SprintRepository.class);
        sprintPbiRepository = mock(SprintPbiRepository.class);
        pbiLinkRepository = mock(PbiLinkRepository.class);
        userRepository = mock(UserRepository.class);
        handler = new UpdatePbiCommandHandler(
                currentUserService, pbiRepository, projectRepository,
                epicRepository, sprintRepository, sprintPbiRepository,
                pbiLinkRepository, userRepository);

        user = new User("Owner", "owner@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        project = new Project(user, "Scrumify", "SCRUM", "desc");
        backlog = new Backlog();
        backlog.setProject(project);

        Epic epic = new Epic();
        epic.setName("Initial Epic");

        pbi = new Pbi();
        pbi.setBacklog(backlog);
        pbi.setEpic(epic);
        pbi.setCreatedBy(user);
        pbi.setCode("SCRUM-1");
        pbi.setTitle("Original");
        pbi.setStatus(PbiStatus.TODO);
        pbi.setPriority(PbiPriority.MEDIUM);

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(user.getId(), user.getFullName(), user.getEmail(), "MEMBER"));
        when(pbiRepository.findById(pbi.getId())).thenReturn(Optional.of(pbi));
        when(projectRepository.findDetailByIdAndUserId(project.getId(), user.getId()))
                .thenReturn(Optional.of(project));
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(pbiRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void handle_clearsNullSprintPreservingHistoryAndAssignsNewSprintRecordingHistory() {
        Sprint oldSprint = new Sprint();
        oldSprint.setName("Old Sprint");
        oldSprint.setStatus(SprintStatus.PLANNED);
        pbi.setSprint(oldSprint);

        PbiResult cleared = handler.handle(new UpdatePbiCommand(
                pbi.getId(),
                true, "Updated Title",
                false, null,
                true, PbiPriority.HIGHEST,
                false, null,
                true, null,
                true, PbiStatus.INPROGRESS,
                true, null,
                false, null,
                true,
                null));

        assertThat(cleared.title()).isEqualTo("Updated Title");
        assertThat(cleared.priority()).isEqualTo("HIGHEST");
        assertThat(cleared.status()).isEqualTo("INPROGRESS");
        assertThat(cleared.epicId()).isNull();
        assertThat(cleared.sprint()).isNull();
        assertThat(pbi.getMoveToTopAt()).isNotNull();
        verify(sprintPbiRepository, never()).deleteAll(any());

        Sprint nextSprint = new Sprint();
        nextSprint.setName("Sprint 2");
        nextSprint.setStatus(SprintStatus.ACTIVE);
        when(sprintRepository.findByIdAndProjectId(nextSprint.getId(), project.getId()))
                .thenReturn(Optional.of(nextSprint));
        when(sprintPbiRepository.existsBySprintIdAndPbiId(nextSprint.getId(), pbi.getId()))
                .thenReturn(false);

        PbiResult assigned = handler.handle(new UpdatePbiCommand(
                pbi.getId(), false, null, false, null, false, null,
                false, null, false, null, false, null, true, nextSprint.getId(), false, null, null, null));

        assertThat(assigned.sprint().id()).isEqualTo(nextSprint.getId());
        verify(sprintPbiRepository).save(any());
    }

    @Test
    void handle_archiveIsIdempotentAndArchivedPbiRejectsNormalUpdatesWith404() {
        pbi.setArchivedAt(Instant.parse("2026-11-20T00:00:00Z"));

        PbiResult archivedResult = handler.handle(new UpdatePbiCommand(
                pbi.getId(), false, null, false, null, false, null,
                false, null, false, null, false, null, false, null, false, null, null, true));

        assertThat(archivedResult.archivedAt()).isEqualTo(Instant.parse("2026-11-20T00:00:00Z"));
        verify(pbiRepository, never()).save(any());

        assertThatThrownBy(() -> handler.handle(new UpdatePbiCommand(
                pbi.getId(), true, "New Title", false, null, false, null,
                false, null, false, null, false, null, false, null, false, null, null, null)))
                .isInstanceOf(PbiNotFoundException.class);
    }

    @Test
    void handle_managesLinkedPbiIdsAndRejectsLockedPbiMutations() {
        Pbi lockedTarget = new Pbi();
        lockedTarget.setBacklog(backlog);
        lockedTarget.setCreatedBy(user);
        lockedTarget.setCode("SCRUM-2");
        lockedTarget.setTitle("Locked Target");
        lockedTarget.setStatus(PbiStatus.DONE);
        lockedTarget.setPriority(PbiPriority.LOW);
        lockedTarget.setLockedAt(Instant.now());

        // Self-link -> 400 FieldValidationException
        assertThatThrownBy(() -> handler.handle(new UpdatePbiCommand(
                pbi.getId(), false, null, false, null, false, null,
                false, null, false, null, false, null, false, null,
                true, List.of(pbi.getId()), null, null)))
                .isInstanceOf(FieldValidationException.class);

        // Link to locked target -> allowed (and circular allowed)
        when(pbiRepository.findActiveByIdInAndProjectId(
                org.mockito.ArgumentMatchers.anyCollection(), org.mockito.ArgumentMatchers.eq(project.getId())))
                .thenReturn(List.of(lockedTarget));
        when(pbiLinkRepository.findBySourcePbiId(pbi.getId())).thenReturn(List.of());

        handler.handle(new UpdatePbiCommand(
                pbi.getId(), false, null, false, null, false, null,
                false, null, false, null, false, null, false, null,
                true, List.of(lockedTarget.getId()), null, null));
        verify(pbiLinkRepository).saveAll(org.mockito.ArgumentMatchers.argThat(links -> links.size() == 1));

        // Empty list unlinks existing outgoing links
        PbiLink existing = new PbiLink();
        existing.setSourcePbi(pbi);
        existing.setTargetPbi(lockedTarget);
        existing.setCreatedBy(user);
        when(pbiLinkRepository.findBySourcePbiId(pbi.getId())).thenReturn(List.of(existing));

        handler.handle(new UpdatePbiCommand(
                pbi.getId(), false, null, false, null, false, null,
                false, null, false, null, false, null, false, null,
                true, List.of(), null, null));
        verify(pbiLinkRepository).deleteAll(List.of(existing));

        // Locked source PBI rejects any mutation with 422 PbiLockedException
        pbi.setLockedAt(Instant.now());
        assertThatThrownBy(() -> handler.handle(new UpdatePbiCommand(
                pbi.getId(), true, "Blocked", false, null, false, null,
                false, null, false, null, false, null, false, null,
                false, null, null, null)))
                .isInstanceOf(PbiLockedException.class);
    }

    @Test
    void handle_setsCompletedAtOnDoneAndClearsWhenMovedOutOfDone() {
        assertThat(pbi.getCompletedAt()).isNull();

        handler.handle(new UpdatePbiCommand(
                pbi.getId(), false, null, false, null, false, null,
                false, null, false, null, true, PbiStatus.DONE, false, null,
                false, null, null, null));
        assertThat(pbi.getStatus()).isEqualTo(PbiStatus.DONE);
        assertThat(pbi.getCompletedAt()).isNotNull();

        handler.handle(new UpdatePbiCommand(
                pbi.getId(), false, null, false, null, false, null,
                false, null, false, null, true, PbiStatus.INPROGRESS, false, null,
                false, null, null, null));
        assertThat(pbi.getStatus()).isEqualTo(PbiStatus.INPROGRESS);
        assertThat(pbi.getCompletedAt()).isNull();
    }
}
