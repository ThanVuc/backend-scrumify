package com.scrumify.scrumify.application.scrum.command.createepic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.JwtClaim;
import com.scrumify.scrumify.application.scrum.repository.EpicRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.user.UserRole;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;

class CreateEpicCommandHandlerTests {

    private CurrentUserService currentUserService;
    private UserRepository userRepository;
    private ProjectRepository projectRepository;
    private EpicRepository epicRepository;
    private CreateEpicCommandHandler handler;

    private User user;
    private Project project;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        userRepository = mock(UserRepository.class);
        projectRepository = mock(ProjectRepository.class);
        epicRepository = mock(EpicRepository.class);
        handler = new CreateEpicCommandHandler(
                currentUserService, userRepository, projectRepository, epicRepository);

        user = new User("Alex", "alex@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        project = new Project(user, "Scrumify", "SCRUM", "desc");
        project.setNextIssueNumber(10);

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(user.getId(), user.getFullName(), user.getEmail(), "MEMBER"));
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(projectRepository.findByIdAndUserIdForUpdate(project.getId(), user.getId()))
                .thenReturn(Optional.of(project));
        when(epicRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void handle_incrementsIssueNumberSetsCreatedByAndReturnsEpic() {
        EpicResult result = handler.handle(new CreateEpicCommand(
                project.getId(), "  Sprint planning  ", "Planning features"));

        assertThat(result.code()).isEqualTo("SCRUM-10");
        assertThat(project.getNextIssueNumber()).isEqualTo(11);
        assertThat(result.name()).isEqualTo("Sprint planning");
        assertThat(result.description()).isEqualTo("Planning features");
        assertThat(result.createdBy()).isEqualTo(new EpicResult.UserSummaryResult(user.getId(), "Alex"));
        assertThat(result.archivedAt()).isNull();
    }

    @Test
    void handle_whenNotProjectMember_throwsProjectNotFoundException() {
        UUID otherProjectId = UUID.randomUUID();
        when(projectRepository.findByIdAndUserIdForUpdate(otherProjectId, user.getId()))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new CreateEpicCommand(otherProjectId, "Epic", null)))
                .isInstanceOf(ProjectNotFoundException.class);
    }
}
