package com.scrumify.scrumify.application.dailynote;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.JwtClaim;
import com.scrumify.scrumify.application.dailynote.command.upsertdailynote.UpsertDailyNoteCommand;
import com.scrumify.scrumify.application.dailynote.command.upsertdailynote.UpsertDailyNoteCommandHandler;
import com.scrumify.scrumify.application.dailynote.model.DailyNoteResult;
import com.scrumify.scrumify.application.dailynote.query.getdailynote.GetDailyNoteQuery;
import com.scrumify.scrumify.application.dailynote.query.getdailynote.GetDailyNoteQueryHandler;
import com.scrumify.scrumify.application.dailynote.repository.ProjectDailyNoteRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.domain.entity.dailynote.ProjectDailyNote;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.user.UserRole;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.exception.DailyNoteForbiddenException;
import com.scrumify.scrumify.domain.exception.DailyNoteVersionConflictException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;

class DailyNoteHandlersTests {

    private static final LocalDate NOTE_DATE = LocalDate.of(2026, 12, 12);

    private CurrentUserService currentUserService;
    private ProjectRepository projectRepository;
    private MemberRepository memberRepository;
    private ProjectDailyNoteRepository dailyNoteRepository;

    private User user;
    private Project project;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        projectRepository = mock(ProjectRepository.class);
        memberRepository = mock(MemberRepository.class);
        dailyNoteRepository = mock(ProjectDailyNoteRepository.class);

        user = new User("Alex", "alex@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        project = new Project(user, "Scrumify", "SCRUM", "desc");

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(user.getId(), user.getFullName(), user.getEmail(), "MEMBER"));
        when(projectRepository.findById(project.getId())).thenReturn(Optional.of(project));
        when(memberRepository.existsByProjectIdAndUserId(project.getId(), user.getId())).thenReturn(true);
        when(dailyNoteRepository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void getDailyNote_returnsDefaultsWhenAbsentPersistedWhenPresentAndValidatesAccess() {
        var handler = new GetDailyNoteQueryHandler(
                currentUserService, projectRepository, memberRepository, dailyNoteRepository);

        when(dailyNoteRepository.findByProjectIdAndNoteDate(project.getId(), NOTE_DATE))
                .thenReturn(Optional.empty());

        DailyNoteResult empty = handler.handle(new GetDailyNoteQuery(project.getId(), NOTE_DATE));
        assertThat(empty.id()).isNull();
        assertThat(empty.projectId()).isEqualTo(project.getId());
        assertThat(empty.noteDate()).isEqualTo(NOTE_DATE);
        assertThat(empty.whatWeDid()).isEmpty();
        assertThat(empty.whatsNext()).isEmpty();
        assertThat(empty.version()).isZero();
        assertThat(empty.createdAt()).isNull();
        assertThat(empty.updatedAt()).isNull();
        verify(dailyNoteRepository, never()).saveAndFlush(any());

        var existing = new ProjectDailyNote();
        existing.setProject(project);
        existing.setNoteDate(NOTE_DATE);
        existing.setWhatWeDid("Did X");
        existing.setWhatsNext("Do Y");
        existing.setVersion(3L);
        when(dailyNoteRepository.findByProjectIdAndNoteDate(project.getId(), NOTE_DATE))
                .thenReturn(Optional.of(existing));

        DailyNoteResult found = handler.handle(new GetDailyNoteQuery(project.getId(), NOTE_DATE));
        assertThat(found.id()).isEqualTo(existing.getId());
        assertThat(found.whatWeDid()).isEqualTo("Did X");
        assertThat(found.whatsNext()).isEqualTo("Do Y");
        assertThat(found.version()).isEqualTo(3L);

        UUID missingProjectId = UUID.randomUUID();
        when(projectRepository.findById(missingProjectId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> handler.handle(new GetDailyNoteQuery(missingProjectId, NOTE_DATE)))
                .isInstanceOf(ProjectNotFoundException.class);

        when(memberRepository.existsByProjectIdAndUserId(project.getId(), user.getId())).thenReturn(false);
        assertThatThrownBy(() -> handler.handle(new GetDailyNoteQuery(project.getId(), NOTE_DATE)))
                .isInstanceOf(DailyNoteForbiddenException.class);
    }

    @Test
    void upsertDailyNote_createsUpdatesAndEnforcesOptimisticConcurrency() {
        var handler = new UpsertDailyNoteCommandHandler(
                currentUserService, projectRepository, memberRepository, dailyNoteRepository);

        // First save with version != 0 -> 409
        when(dailyNoteRepository.findByProjectIdAndNoteDate(project.getId(), NOTE_DATE))
                .thenReturn(Optional.empty());
        assertThatThrownBy(() -> handler.handle(new UpsertDailyNoteCommand(
                project.getId(), NOTE_DATE, "Did A", "Next B", 1L)))
                .isInstanceOf(DailyNoteVersionConflictException.class);

        // First save with version = 0 -> creates with version = 1
        DailyNoteResult created = handler.handle(new UpsertDailyNoteCommand(
                project.getId(), NOTE_DATE, "Did A", "Next B", 0L));
        assertThat(created.id()).isNotNull();
        assertThat(created.version()).isEqualTo(1L);
        assertThat(created.whatWeDid()).isEqualTo("Did A");
        assertThat(created.whatsNext()).isEqualTo("Next B");

        // Concurrent insert hits unique constraint -> 409
        when(dailyNoteRepository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate"));
        assertThatThrownBy(() -> handler.handle(new UpsertDailyNoteCommand(
                project.getId(), NOTE_DATE, "Did A", "Next B", 0L)))
                .isInstanceOf(DailyNoteVersionConflictException.class);

        // Existing note: stale version -> 409
        var existing = new ProjectDailyNote();
        existing.setProject(project);
        existing.setNoteDate(NOTE_DATE);
        existing.setVersion(2L);
        when(dailyNoteRepository.findByProjectIdAndNoteDate(project.getId(), NOTE_DATE))
                .thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> handler.handle(new UpsertDailyNoteCommand(
                project.getId(), NOTE_DATE, "Did A2", "Next B2", 1L)))
                .isInstanceOf(DailyNoteVersionConflictException.class);

        // Existing note: matching version -> increments version to 3
        when(dailyNoteRepository.updateWithVersion(
                eq(existing.getId()), eq(2L), eq("Did A2"), eq("Next B2"), any()))
                .thenReturn(1);
        DailyNoteResult updated = handler.handle(new UpsertDailyNoteCommand(
                project.getId(), NOTE_DATE, "Did A2", "Next B2", 2L));
        assertThat(updated.version()).isEqualTo(3L);
        assertThat(updated.whatWeDid()).isEqualTo("Did A2");
        assertThat(updated.whatsNext()).isEqualTo("Next B2");

        // Existing note: concurrent update causes 0 rows updated -> 409
        when(dailyNoteRepository.updateWithVersion(
                eq(existing.getId()), eq(2L), any(), any(), any()))
                .thenReturn(0);
        assertThatThrownBy(() -> handler.handle(new UpsertDailyNoteCommand(
                project.getId(), NOTE_DATE, "Did A3", "Next B3", 2L)))
                .isInstanceOf(DailyNoteVersionConflictException.class);
    }
}
