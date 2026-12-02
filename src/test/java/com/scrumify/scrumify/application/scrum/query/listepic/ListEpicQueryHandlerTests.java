package com.scrumify.scrumify.application.scrum.query.listepic;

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
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;

class ListEpicQueryHandlerTests {

    private CurrentUserService currentUserService;
    private ProjectRepository projectRepository;
    private EpicRepository epicRepository;
    private PbiRepository pbiRepository;
    private ListEpicQueryHandler handler;

    private User user;
    private Project project;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        projectRepository = mock(ProjectRepository.class);
        epicRepository = mock(EpicRepository.class);
        pbiRepository = mock(PbiRepository.class);
        handler = new ListEpicQueryHandler(currentUserService, projectRepository, epicRepository, pbiRepository);

        user = new User("Alex", "alex@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        project = new Project(user, "Scrumify", "SCRUM", "desc");

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(user.getId(), user.getFullName(), user.getEmail(), "MEMBER"));
        when(projectRepository.findDetailByIdAndUserId(project.getId(), user.getId()))
                .thenReturn(Optional.of(project));
    }

    @Test
    void handle_computesRoundedPerEpicAndOverallStatistics() {
        Epic epic1 = new Epic();
        epic1.setProject(project);
        epic1.setCreatedBy(user);
        epic1.setCode("SCRUM-10");
        epic1.setName("Epic 1");

        Epic epic2 = new Epic();
        epic2.setProject(project);
        epic2.setCreatedBy(user);
        epic2.setCode("SCRUM-11");
        epic2.setName("Epic 2");

        Pbi p1 = new Pbi();
        p1.setEpic(epic1);
        p1.setStatus(PbiStatus.DONE);

        Pbi p2 = new Pbi();
        p2.setEpic(epic1);
        p2.setStatus(PbiStatus.INPROGRESS);

        Pbi p3 = new Pbi();
        p3.setEpic(epic1);
        p3.setStatus(PbiStatus.TODO);

        when(epicRepository.findActiveByProjectId(project.getId(), null)).thenReturn(List.of(epic1, epic2));
        when(pbiRepository.findActiveByEpicIdIn(List.of(epic1.getId(), epic2.getId())))
                .thenReturn(List.of(p1, p2, p3));

        EpicListResult result = handler.handle(new ListEpicQuery(project.getId(), null));

        assertThat(result.items()).hasSize(2);
        assertThat(result.items().get(0).statistic()).isEqualTo(
                new EpicListResult.EpicItemStatisticResult(1, 1, 33));
        assertThat(result.items().get(1).statistic()).isEqualTo(
                new EpicListResult.EpicItemStatisticResult(0, 0, 0));
        assertThat(result.statistic()).isEqualTo(
                new EpicListResult.EpicStatisticResult(2, 3, 33));
    }

    @Test
    void handle_whenNoEpics_returnsZeros() {
        when(epicRepository.findActiveByProjectId(project.getId(), "missing")).thenReturn(List.of());

        EpicListResult result = handler.handle(new ListEpicQuery(project.getId(), "missing"));

        assertThat(result.items()).isEmpty();
        assertThat(result.statistic()).isEqualTo(new EpicListResult.EpicStatisticResult(0, 0, 0));
    }

    @Test
    void handle_whenNotMember_throwsProjectNotFoundException() {
        UUID otherProjectId = UUID.randomUUID();
        when(projectRepository.findDetailByIdAndUserId(otherProjectId, user.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new ListEpicQuery(otherProjectId, null)))
                .isInstanceOf(ProjectNotFoundException.class);
    }
}
