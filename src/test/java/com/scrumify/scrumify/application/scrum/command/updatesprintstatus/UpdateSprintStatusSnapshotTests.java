package com.scrumify.scrumify.application.scrum.command.updatesprintstatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.JwtClaim;
import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveSubmissionRepository;
import com.scrumify.scrumify.application.retrospective.repository.SprintRetrospectiveRepository;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.application.statistic.model.SprintTaskStatRow;
import com.scrumify.scrumify.application.statistic.repository.SprintCompletionSnapshotRepository;
import com.scrumify.scrumify.application.statistic.repository.StatisticRepository;
import com.scrumify.scrumify.domain.entity.backlog.Backlog;
import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.pbi.PbiPriority;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.retrospective.SprintRetrospective;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.entity.statistic.SprintCompletionSnapshot;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.task.TaskWorkType;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.user.UserRole;
import com.scrumify.scrumify.domain.entity.user.UserStatus;

class UpdateSprintStatusSnapshotTests {

    @Test
    void completeSprint_capturesSnapshotBeforeReturningUnfinishedPbis() {
        var currentUserService = mock(CurrentUserService.class);
        var projectRepository = mock(ProjectRepository.class);
        var sprintRepository = mock(SprintRepository.class);
        var pbiRepository = mock(PbiRepository.class);
        var memberRepository = mock(MemberRepository.class);
        var retrospectiveRepository = mock(SprintRetrospectiveRepository.class);
        var submissionRepository = mock(RetrospectiveSubmissionRepository.class);
        var statisticRepository = mock(StatisticRepository.class);
        var snapshotRepository = mock(SprintCompletionSnapshotRepository.class);

        var handler = new UpdateSprintStatusCommandHandler(
                currentUserService, projectRepository, sprintRepository, pbiRepository,
                memberRepository, retrospectiveRepository, submissionRepository,
                statisticRepository, snapshotRepository);

        User user = new User("Owner", "owner@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        Project project = new Project(user, "Scrumify", "SCRUM", "desc");
        Backlog backlog = new Backlog();
        backlog.setProject(project);

        Sprint active = new Sprint();
        active.setProject(project);
        active.setCreatedBy(user);
        active.setCode("SPR-1");
        active.setName("Sprint 1");
        active.setStatus(SprintStatus.ACTIVE);
        active.setStartDate(LocalDate.of(2026, 12, 1));
        active.setEndDate(LocalDate.of(2026, 12, 14));

        Pbi donePbi = new Pbi();
        donePbi.setBacklog(backlog);
        donePbi.setSprint(active);
        donePbi.setCreatedBy(user);
        donePbi.setCode("SCRUM-1");
        donePbi.setTitle("Done");
        donePbi.setStatus(PbiStatus.DONE);
        donePbi.setPriority(PbiPriority.HIGH);
        donePbi.setStoryPoints(8);

        Pbi unfinishedPbi = new Pbi();
        unfinishedPbi.setBacklog(backlog);
        unfinishedPbi.setSprint(active);
        unfinishedPbi.setCreatedBy(user);
        unfinishedPbi.setCode("SCRUM-2");
        unfinishedPbi.setTitle("Unfinished");
        unfinishedPbi.setStatus(PbiStatus.INPROGRESS);
        unfinishedPbi.setPriority(PbiPriority.MEDIUM);
        unfinishedPbi.setStoryPoints(5);

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(user.getId(), user.getFullName(), user.getEmail(), "MEMBER"));
        when(projectRepository.findDetailByIdAndUserId(project.getId(), user.getId()))
                .thenReturn(Optional.of(project));
        when(sprintRepository.findByIdAndProjectIdWithCreator(active.getId(), project.getId()))
                .thenReturn(Optional.of(active));
        when(memberRepository.countByProjectId(project.getId())).thenReturn(1L);
        var retro = new SprintRetrospective();
        when(retrospectiveRepository.findBySprintId(active.getId())).thenReturn(Optional.of(retro));
        when(submissionRepository.countByRetrospectiveId(retro.getId())).thenReturn(1L);
        when(pbiRepository.findActiveBySprintId(active.getId())).thenReturn(List.of(donePbi, unfinishedPbi));
        when(statisticRepository.findActiveTasksBySprintId(active.getId())).thenReturn(List.of(
                new SprintTaskStatRow(UUID.randomUUID(), TaskStatus.DONE, TaskWorkType.DEVELOPMENT, new BigDecimal("6.00")),
                new SprintTaskStatRow(UUID.randomUUID(), TaskStatus.TODO, TaskWorkType.TESTING, new BigDecimal("4.50"))));
        when(statisticRepository.sumTotalLoggedHoursForSprint(active.getId())).thenReturn(new BigDecimal("9.25"));
        when(sprintRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        handler.handle(new UpdateSprintStatusCommand(project.getId(), active.getId(), SprintStatusAction.COMPLETE));

        ArgumentCaptor<SprintCompletionSnapshot> captor = ArgumentCaptor.forClass(SprintCompletionSnapshot.class);
        verify(snapshotRepository).save(captor.capture());
        SprintCompletionSnapshot savedSnapshot = captor.getValue();
        assertThat(savedSnapshot.getSprint()).isEqualTo(active);
        assertThat(savedSnapshot.getCommittedStoryPoints()).isEqualTo(13);
        assertThat(savedSnapshot.getDeliveredStoryPoints()).isEqualTo(8);
        assertThat(savedSnapshot.getCommittedPbisCount()).isEqualTo(2);
        assertThat(savedSnapshot.getCompletedPbisCount()).isEqualTo(1);
        assertThat(savedSnapshot.getTotalTasksCount()).isEqualTo(2);
        assertThat(savedSnapshot.getCompletedTasksCount()).isEqualTo(1);
        assertThat(savedSnapshot.getEstimatedHours()).isEqualByComparingTo("10.50");
        assertThat(savedSnapshot.getLoggedHours()).isEqualByComparingTo("9.25");

        assertThat(unfinishedPbi.getSprint()).isNull();
        assertThat(donePbi.getLockedAt()).isNotNull();
    }
}
