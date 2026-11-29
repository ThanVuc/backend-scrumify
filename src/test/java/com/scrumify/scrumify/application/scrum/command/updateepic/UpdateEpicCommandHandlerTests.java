package com.scrumify.scrumify.application.scrum.command.updateepic;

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
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.JwtClaim;
import com.scrumify.scrumify.application.scrum.command.createepic.EpicResult;
import com.scrumify.scrumify.application.scrum.repository.EpicRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.domain.entity.epic.Epic;
import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.user.UserRole;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.exception.EpicNotFoundException;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;

class UpdateEpicCommandHandlerTests {

    private CurrentUserService currentUserService;
    private EpicRepository epicRepository;
    private ProjectRepository projectRepository;
    private PbiRepository pbiRepository;
    private UpdateEpicCommandHandler handler;

    private User user;
    private Project project;
    private Epic epic;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        epicRepository = mock(EpicRepository.class);
        projectRepository = mock(ProjectRepository.class);
        pbiRepository = mock(PbiRepository.class);
        handler = new UpdateEpicCommandHandler(
                currentUserService, epicRepository, projectRepository, pbiRepository);

        user = new User("Alex", "alex@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        project = new Project(user, "Scrumify", "SCRUM", "desc");
        epic = new Epic();
        epic.setProject(project);
        epic.setCreatedBy(user);
        epic.setCode("SCRUM-10");
        epic.setName("Initial");

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(user.getId(), user.getFullName(), user.getEmail(), "MEMBER"));
        when(epicRepository.findById(epic.getId())).thenReturn(Optional.of(epic));
        when(projectRepository.findDetailByIdAndUserId(project.getId(), user.getId()))
                .thenReturn(Optional.of(project));
        when(epicRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void handle_replacesPbiAssignmentsAndUpdatesMetadata() {
        Pbi oldPbi = new Pbi();
        oldPbi.setEpic(epic);
        Pbi newPbi = new Pbi();

        when(pbiRepository.findActiveByIdInAndProjectId(List.of(newPbi.getId()), project.getId()))
                .thenReturn(List.of(newPbi));
        when(pbiRepository.findActiveByEpicId(epic.getId())).thenReturn(List.of(oldPbi));

        EpicResult result = handler.handle(new UpdateEpicCommand(
                epic.getId(),
                true, "Updated Epic",
                false, null,
                true, List.of(newPbi.getId(), newPbi.getId()),
                null));

        assertThat(result.name()).isEqualTo("Updated Epic");
        assertThat(oldPbi.getEpic()).isNull();
        assertThat(newPbi.getEpic()).isEqualTo(epic);
        verify(pbiRepository).saveAll(List.of(oldPbi, newPbi));
    }

    @Test
    void handle_whenRequestedPbiInvalid_throwsPbiNotFoundException() {
        UUID missingPbiId = UUID.randomUUID();
        when(pbiRepository.findActiveByIdInAndProjectId(List.of(missingPbiId), project.getId()))
                .thenReturn(List.of());

        assertThatThrownBy(() -> handler.handle(new UpdateEpicCommand(
                epic.getId(), false, null, false, null, true, List.of(missingPbiId), null)))
                .isInstanceOf(PbiNotFoundException.class);
    }

    @Test
    void handle_archiveIsIdempotentAndArchivedEpicRejectsNormalUpdatesWith404() {
        epic.setArchivedAt(Instant.parse("2026-11-29T00:00:00Z"));

        EpicResult archived = handler.handle(new UpdateEpicCommand(
                epic.getId(), false, null, false, null, false, null, true));

        assertThat(archived.archivedAt()).isEqualTo(Instant.parse("2026-11-29T00:00:00Z"));
        verify(epicRepository, never()).save(any());

        assertThatThrownBy(() -> handler.handle(new UpdateEpicCommand(
                epic.getId(), true, "Renamed", false, null, false, null, null)))
                .isInstanceOf(EpicNotFoundException.class);
    }
}
