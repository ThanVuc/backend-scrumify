package com.scrumify.scrumify.application.dailynews;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.JwtClaim;
import com.scrumify.scrumify.application.dailynews.command.recordprojectvisit.RecordProjectVisitCommand;
import com.scrumify.scrumify.application.dailynews.command.recordprojectvisit.RecordProjectVisitCommandHandler;
import com.scrumify.scrumify.application.dailynews.model.DailyNewsResult;
import com.scrumify.scrumify.application.dailynews.model.ProjectVisitResult;
import com.scrumify.scrumify.application.dailynews.query.getdailynews.GetDailyNewsQueryHandler;
import com.scrumify.scrumify.application.dailynews.repository.DailyNewsRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.user.UserRole;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.exception.DailyNewsForbiddenException;
import com.scrumify.scrumify.domain.exception.ProjectNotFoundException;
import com.scrumify.scrumify.domain.exception.UserNotFoundException;

class DailyNewsHandlersTests {

    private CurrentUserService currentUserService;
    private ProjectRepository projectRepository;
    private MemberRepository memberRepository;
    private DailyNewsRepository dailyNewsRepository;

    private User user;
    private Project project;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        projectRepository = mock(ProjectRepository.class);
        memberRepository = mock(MemberRepository.class);
        dailyNewsRepository = mock(DailyNewsRepository.class);

        user = new User("Alex", "alex@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        project = new Project(user, "Scrumify", "SCRUM", "desc");

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(user.getId(), user.getFullName(), user.getEmail(), "MEMBER"));
        when(projectRepository.findById(project.getId())).thenReturn(Optional.of(project));
        when(memberRepository.existsByProjectIdAndUserId(project.getId(), user.getId())).thenReturn(true);
    }

    @Test
    void getDailyNews_loadsOverviewTop5TasksAndTop5RecentProjects() {
        var handler = new GetDailyNewsQueryHandler(currentUserService, dailyNewsRepository);

        var overview = new DailyNewsResult.OverviewResult(7, 2, 41, 48, 3);
        var task = new DailyNewsResult.ContinueWorkingTaskResult(
                UUID.randomUUID(), "TASK-1", "Build API", "INPROGRESS", "HIGH",
                LocalDate.of(2026, 12, 16), UUID.randomUUID(),
                new DailyNewsResult.ProjectSummaryResult(project.getId(), "Scrumify", "SCRUM"),
                new DailyNewsResult.SprintSummaryResult(UUID.randomUUID(), "Sprint 4"),
                Instant.parse("2026-12-16T01:00:00Z"));
        var recent = new DailyNewsResult.RecentProjectResult(
                project.getId(), "Scrumify", "SCRUM",
                new DailyNewsResult.ActiveSprintSummaryResult(UUID.randomUUID(), "Sprint 4", "ACTIVE"),
                18, 20, Instant.parse("2026-12-16T02:00:00Z"));

        when(dailyNewsRepository.loadOverview(user.getId())).thenReturn(overview);
        when(dailyNewsRepository.findTopContinueWorkingTasks(user.getId(), 5)).thenReturn(List.of(task));
        when(dailyNewsRepository.findTopRecentProjects(user.getId(), 5)).thenReturn(List.of(recent));

        DailyNewsResult result = handler.handle();
        assertThat(result.overview()).isEqualTo(overview);
        assertThat(result.continueWorkingTasks()).containsExactly(task);
        assertThat(result.recentProjects()).containsExactly(recent);

        when(currentUserService.getCurrentUser()).thenReturn(null);
        assertThatThrownBy(handler::handle).isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void recordProjectVisit_upsertsWhenMemberAndValidatesProjectAndAccess() {
        var handler = new RecordProjectVisitCommandHandler(
                currentUserService, projectRepository, memberRepository, dailyNewsRepository);

        Instant now = Instant.parse("2026-12-16T02:05:00Z");
        when(dailyNewsRepository.upsertProjectVisit(eq(user.getId()), eq(project.getId()), any()))
                .thenReturn(now);

        ProjectVisitResult result = handler.handle(new RecordProjectVisitCommand(project.getId()));
        assertThat(result.projectId()).isEqualTo(project.getId());
        assertThat(result.userId()).isEqualTo(user.getId());
        assertThat(result.lastVisitedAt()).isEqualTo(now);
        verify(dailyNewsRepository).upsertProjectVisit(eq(user.getId()), eq(project.getId()), any());

        UUID missingId = UUID.randomUUID();
        when(projectRepository.findById(missingId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> handler.handle(new RecordProjectVisitCommand(missingId)))
                .isInstanceOf(ProjectNotFoundException.class);

        when(memberRepository.existsByProjectIdAndUserId(project.getId(), user.getId())).thenReturn(false);
        assertThatThrownBy(() -> handler.handle(new RecordProjectVisitCommand(project.getId())))
                .isInstanceOf(DailyNewsForbiddenException.class);
    }
}
