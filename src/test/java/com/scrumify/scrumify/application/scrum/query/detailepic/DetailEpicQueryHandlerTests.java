package com.scrumify.scrumify.application.scrum.query.detailepic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.user.UserRole;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.exception.EpicNotFoundException;

class DetailEpicQueryHandlerTests {

    private CurrentUserService currentUserService;
    private EpicRepository epicRepository;
    private ProjectRepository projectRepository;
    private PbiRepository pbiRepository;
    private DetailEpicQueryHandler handler;

    private User user;
    private Project project;
    private Epic epic;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        epicRepository = mock(EpicRepository.class);
        projectRepository = mock(ProjectRepository.class);
        pbiRepository = mock(PbiRepository.class);
        handler = new DetailEpicQueryHandler(currentUserService, epicRepository, projectRepository, pbiRepository);

        user = new User("Alex", "alex@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        project = new Project(user, "Scrumify", "SCRUM", "desc");
        epic = new Epic();
        epic.setProject(project);
        epic.setCreatedBy(user);
        epic.setCode("SCRUM-10");
        epic.setName("Sprint planning");

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(user.getId(), user.getFullName(), user.getEmail(), "MEMBER"));
    }

    @Test
    void handle_returnsEpicDetailWithBacklogItemsAndCreatedBy() {
        Pbi pbi = new Pbi();
        pbi.setCode("SCRUM-12");
        pbi.setTitle("Add Sprint board");
        pbi.setStatus(PbiStatus.TODO);
        pbi.setStoryPoints(5);

        when(epicRepository.findActiveById(epic.getId())).thenReturn(Optional.of(epic));
        when(projectRepository.findDetailByIdAndUserId(project.getId(), user.getId()))
                .thenReturn(Optional.of(project));
        when(pbiRepository.findActiveByEpicId(epic.getId())).thenReturn(List.of(pbi));

        EpicDetailResult result = handler.handle(new DetailEpicQuery(epic.getId()));

        assertThat(result.id()).isEqualTo(epic.getId());
        assertThat(result.code()).isEqualTo("SCRUM-10");
        assertThat(result.createdBy()).isEqualTo(new EpicResult.UserSummaryResult(user.getId(), "Alex"));
        assertThat(result.backlogItems()).containsExactly(
                new EpicDetailResult.EpicBacklogItemResult(
                        pbi.getId(), "Add Sprint board", "TODO", "SCRUM-12", 5));
    }

    @Test
    void handle_whenMissingOrNotMember_throwsEpicNotFoundException() {
        UUID missingId = UUID.randomUUID();
        when(epicRepository.findActiveById(missingId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new DetailEpicQuery(missingId)))
                .isInstanceOf(EpicNotFoundException.class);

        when(epicRepository.findActiveById(epic.getId())).thenReturn(Optional.of(epic));
        when(projectRepository.findDetailByIdAndUserId(project.getId(), user.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new DetailEpicQuery(epic.getId())))
                .isInstanceOf(EpicNotFoundException.class);
    }
}
