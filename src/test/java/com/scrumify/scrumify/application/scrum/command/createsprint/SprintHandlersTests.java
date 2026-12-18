package com.scrumify.scrumify.application.scrum.command.createsprint;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.scrumify.scrumify.application.auth.repository.UserRepository;
import com.scrumify.scrumify.application.common.interfaces.CurrentUserService;
import com.scrumify.scrumify.application.common.model.JwtClaim;
import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveSubmissionRepository;
import com.scrumify.scrumify.application.retrospective.repository.SprintRetrospectiveRepository;
import com.scrumify.scrumify.application.scrum.command.addpbitosprint.AddPbiToSprintCommand;
import com.scrumify.scrumify.application.scrum.command.addpbitosprint.AddPbiToSprintCommandHandler;
import com.scrumify.scrumify.application.scrum.command.addpbitosprint.AddPbiToSprintResult;
import com.scrumify.scrumify.application.scrum.command.updatesprint.UpdateSprintCommand;
import com.scrumify.scrumify.application.scrum.command.updatesprint.UpdateSprintCommandHandler;
import com.scrumify.scrumify.application.scrum.command.updatesprintstatus.SprintStatusAction;
import com.scrumify.scrumify.application.scrum.command.updatesprintstatus.SprintStatusResult;
import com.scrumify.scrumify.application.scrum.command.updatesprintstatus.UpdateSprintStatusCommand;
import com.scrumify.scrumify.application.scrum.command.updatesprintstatus.UpdateSprintStatusCommandHandler;
import com.scrumify.scrumify.application.scrum.query.detailsprint.DetailSprintQuery;
import com.scrumify.scrumify.application.scrum.query.detailsprint.DetailSprintQueryHandler;
import com.scrumify.scrumify.application.scrum.query.listsprint.ListSprintQuery;
import com.scrumify.scrumify.application.scrum.query.listsprint.ListSprintQueryHandler;
import com.scrumify.scrumify.application.scrum.query.listsprint.SprintListResult;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.PbiRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintPbiRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.domain.entity.backlog.Backlog;
import com.scrumify.scrumify.domain.entity.pbi.Pbi;
import com.scrumify.scrumify.domain.entity.pbi.PbiPriority;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.retrospective.SprintRetrospective;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;
import com.scrumify.scrumify.domain.entity.sprint.SprintPbi;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.user.UserRole;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.exception.InvalidSprintDateRangeException;
import com.scrumify.scrumify.domain.exception.PbiNotFoundException;
import com.scrumify.scrumify.domain.exception.RetrospectiveInvalidStateException;
import com.scrumify.scrumify.domain.exception.SprintActiveAlreadyExistsException;
import com.scrumify.scrumify.domain.exception.SprintCompletedException;
import com.scrumify.scrumify.domain.exception.SprintDateModificationNotAllowedException;
import com.scrumify.scrumify.domain.exception.SprintIdMismatchException;
import com.scrumify.scrumify.domain.exception.SprintInvalidStatusTransitionException;
import com.scrumify.scrumify.domain.exception.SprintNotFoundException;

class SprintHandlersTests {

    private CurrentUserService currentUserService;
    private UserRepository userRepository;
    private ProjectRepository projectRepository;
    private SprintRepository sprintRepository;
    private PbiRepository pbiRepository;
    private SprintPbiRepository sprintPbiRepository;

    private User creator;
    private Project project;
    private Backlog backlog;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        userRepository = mock(UserRepository.class);
        projectRepository = mock(ProjectRepository.class);
        sprintRepository = mock(SprintRepository.class);
        pbiRepository = mock(PbiRepository.class);
        sprintPbiRepository = mock(SprintPbiRepository.class);

        creator = new User("Alex", "alex@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        project = new Project(creator, "Scrumify", "SCRUM", "desc");
        project.setNextIssueNumber(20);
        backlog = new Backlog();
        backlog.setProject(project);

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(creator.getId(), creator.getFullName(), creator.getEmail(), "MEMBER"));
        when(userRepository.findById(creator.getId())).thenReturn(Optional.of(creator));
        when(projectRepository.findByIdAndUserIdForUpdate(project.getId(), creator.getId()))
                .thenReturn(Optional.of(project));
        when(projectRepository.findDetailByIdAndUserId(project.getId(), creator.getId()))
                .thenReturn(Optional.of(project));
        when(sprintRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createSprint_generatesCodeAndPlannedStatus_andValidatesDateRange() {
        var handler = new CreateSprintCommandHandler(
                currentUserService, userRepository, projectRepository, sprintRepository);

        SprintResult result = handler.handle(new CreateSprintCommand(
                project.getId(), "Sprint 1", "Goal",
                LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 27)));

        assertThat(result.code()).isEqualTo("SCRUM-20");
        assertThat(project.getNextIssueNumber()).isEqualTo(21);
        assertThat(result.status()).isEqualTo("PLANNED");
        assertThat(result.name()).isEqualTo("Sprint 1");
        assertThat(result.createdBy().id()).isEqualTo(creator.getId());

        assertThatThrownBy(() -> handler.handle(new CreateSprintCommand(
                project.getId(), "Sprint 2", null,
                LocalDate.of(2026, 11, 27), LocalDate.of(2026, 11, 16))))
                .isInstanceOf(InvalidSprintDateRangeException.class);
    }

    @Test
    void listSprints_computesPerSprintAndOverallStatistics() {
        Sprint active = buildSprint("SCRUM-20", "Sprint 2", SprintStatus.ACTIVE);
        Sprint completed = buildSprint("SCRUM-19", "Sprint 1", SprintStatus.COMPLETED);
        Sprint planned = buildSprint("SCRUM-21", "Sprint 3", SprintStatus.PLANNED);

        Pbi activeDone = buildPbi("SCRUM-1", PbiStatus.DONE, 5, active);
        Pbi activeTodo = buildPbi("SCRUM-2", PbiStatus.TODO, 3, active);
        Pbi completedDone = buildPbi("SCRUM-3", PbiStatus.DONE, 8, completed);
        Pbi returnedUnfinished = buildPbi("SCRUM-4", PbiStatus.TODO, 2, null);

        SprintPbi spDone = new SprintPbi();
        spDone.setSprint(completed);
        spDone.setPbi(completedDone);
        SprintPbi spReturned = new SprintPbi();
        spReturned.setSprint(completed);
        spReturned.setPbi(returnedUnfinished);

        when(sprintRepository.findByProjectIdWithFilters(project.getId(), null, null, null))
                .thenReturn(List.of(planned, active, completed));
        when(pbiRepository.findActiveBySprintIdIn(List.of(planned.getId(), active.getId(), completed.getId())))
                .thenReturn(List.of(activeDone, activeTodo, completedDone));
        when(sprintPbiRepository.findBySprintIdInWithActivePbis(List.of(completed.getId())))
                .thenReturn(List.of(spDone, spReturned));

        var handler = new ListSprintQueryHandler(
                currentUserService, projectRepository, sprintRepository, pbiRepository, sprintPbiRepository);
        SprintListResult result = handler.handle(new ListSprintQuery(project.getId(), null, null, null));

        assertThat(result.items()).hasSize(3);
        assertThat(result.items().get(0).pbisCount()).isEqualTo(0);
        assertThat(result.items().get(1).pbisCount()).isEqualTo(2);
        assertThat(result.items().get(1).spCount()).isEqualTo(8);
        assertThat(result.items().get(1).resolvedSp()).isEqualTo(5);
        assertThat(result.items().get(2).pbisCount()).isEqualTo(2);
        assertThat(result.items().get(2).spCount()).isEqualTo(10);
        assertThat(result.items().get(2).resolvedSp()).isEqualTo(8);

        assertThat(result.statistic().activeVelocity()).isEqualTo(5);
        assertThat(result.statistic().pace()).isEqualTo(8.0);
        assertThat(result.statistic().completedPbisCount()).isEqualTo(2);
        assertThat(result.statistic().avgCommitment()).isEqualTo(6.0);
    }

    @Test
    void listSprints_whenEmpty_returnsZeros() {
        when(sprintRepository.findByProjectIdWithFilters(project.getId(), null, null, "none"))
                .thenReturn(List.of());
        var handler = new ListSprintQueryHandler(
                currentUserService, projectRepository, sprintRepository, pbiRepository, sprintPbiRepository);

        SprintListResult result = handler.handle(new ListSprintQuery(project.getId(), null, null, "none"));
        assertThat(result.items()).isEmpty();
        assertThat(result.statistic()).isEqualTo(new SprintListResult.SprintStatisticResult(0, 0.0, 0, 0.0));
    }

    @Test
    void detailSprint_returnsSprintOrThrows404() {
        Sprint sprint = buildSprint("SCRUM-20", "Sprint 1", SprintStatus.PLANNED);
        when(sprintRepository.findByIdAndProjectIdWithCreator(sprint.getId(), project.getId()))
                .thenReturn(Optional.of(sprint));

        var handler = new DetailSprintQueryHandler(currentUserService, projectRepository, sprintRepository);
        var detail = handler.handle(new DetailSprintQuery(project.getId(), sprint.getId()));
        assertThat(detail.sprint().id()).isEqualTo(sprint.getId());

        UUID missingId = UUID.randomUUID();
        when(sprintRepository.findByIdAndProjectIdWithCreator(missingId, project.getId()))
                .thenReturn(Optional.empty());
        assertThatThrownBy(() -> handler.handle(new DetailSprintQuery(project.getId(), missingId)))
                .isInstanceOf(SprintNotFoundException.class);
    }

    @Test
    void updateSprint_enforcesStatusAndDateRules() {
        var handler = new UpdateSprintCommandHandler(currentUserService, projectRepository, sprintRepository);

        Sprint planned = buildSprint("SCRUM-20", "Sprint 1", SprintStatus.PLANNED);
        planned.setStartDate(LocalDate.of(2026, 11, 16));
        planned.setEndDate(LocalDate.of(2026, 11, 27));
        when(sprintRepository.findByIdAndProjectIdWithCreator(planned.getId(), project.getId()))
                .thenReturn(Optional.of(planned));

        SprintResult updated = handler.handle(new UpdateSprintCommand(
                project.getId(), planned.getId(), true, "Sprint 1 Updated", true, "New goal",
                false, null, false, null));
        assertThat(updated.name()).isEqualTo("Sprint 1 Updated");
        assertThat(updated.goal()).isEqualTo("New goal");

        assertThatThrownBy(() -> handler.handle(new UpdateSprintCommand(
                project.getId(), planned.getId(), false, null, false, null,
                false, null, true, LocalDate.of(2026, 11, 10))))
                .isInstanceOf(InvalidSprintDateRangeException.class);

        Sprint active = buildSprint("SCRUM-21", "Sprint 2", SprintStatus.ACTIVE);
        when(sprintRepository.findByIdAndProjectIdWithCreator(active.getId(), project.getId()))
                .thenReturn(Optional.of(active));
        assertThatThrownBy(() -> handler.handle(new UpdateSprintCommand(
                project.getId(), active.getId(), false, null, false, null,
                true, LocalDate.of(2026, 11, 17), false, null)))
                .isInstanceOf(SprintDateModificationNotAllowedException.class);

        Sprint completed = buildSprint("SCRUM-22", "Sprint 3", SprintStatus.COMPLETED);
        when(sprintRepository.findByIdAndProjectIdWithCreator(completed.getId(), project.getId()))
                .thenReturn(Optional.of(completed));
        assertThatThrownBy(() -> handler.handle(new UpdateSprintCommand(
                project.getId(), completed.getId(), true, "X", false, null,
                false, null, false, null)))
                .isInstanceOf(SprintCompletedException.class);
    }

    @Test
    void addPbisToSprint_deduplicatesAndPreservesHistory() {
        var handler = new AddPbiToSprintCommandHandler(
                currentUserService, projectRepository, sprintRepository, pbiRepository, sprintPbiRepository);
        Sprint planned = buildSprint("SCRUM-20", "Sprint 1", SprintStatus.PLANNED);
        Pbi pbi1 = buildPbi("SCRUM-1", PbiStatus.TODO, 3, null);
        Pbi pbi2 = buildPbi("SCRUM-2", PbiStatus.INPROGRESS, 5, null);

        when(sprintRepository.findByIdAndProjectId(planned.getId(), project.getId()))
                .thenReturn(Optional.of(planned));
        when(pbiRepository.findActiveByIdInAndProjectId(any(), any()))
                .thenReturn(List.of(pbi1, pbi2));
        when(sprintPbiRepository.existsBySprintIdAndPbiId(planned.getId(), pbi1.getId())).thenReturn(false);
        when(sprintPbiRepository.existsBySprintIdAndPbiId(planned.getId(), pbi2.getId())).thenReturn(true);

        AddPbiToSprintResult result = handler.handle(new AddPbiToSprintCommand(
                project.getId(), planned.getId(), planned.getId(),
                List.of(pbi1.getId(), pbi2.getId(), pbi1.getId())));

        assertThat(result.pbis()).containsExactly(pbi1.getId(), pbi2.getId());
        assertThat(pbi1.getSprint()).isEqualTo(planned);
        assertThat(pbi2.getSprint()).isEqualTo(planned);
        verify(sprintPbiRepository).save(any());

        assertThatThrownBy(() -> handler.handle(new AddPbiToSprintCommand(
                project.getId(), planned.getId(), UUID.randomUUID(), List.of(pbi1.getId()))))
                .isInstanceOf(SprintIdMismatchException.class);

        when(pbiRepository.findActiveByIdInAndProjectId(any(), any())).thenReturn(List.of(pbi1));
        assertThatThrownBy(() -> handler.handle(new AddPbiToSprintCommand(
                project.getId(), planned.getId(), null, List.of(pbi1.getId(), pbi2.getId()))))
                .isInstanceOf(PbiNotFoundException.class);
    }

    @Test
    void updateSprintStatus_handlesStartConflictAndCompletePartitioning() {
        var memberRepository = mock(MemberRepository.class);
        var retrospectiveRepository = mock(SprintRetrospectiveRepository.class);
        var submissionRepository = mock(RetrospectiveSubmissionRepository.class);
        var statisticRepository = mock(
                com.scrumify.scrumify.application.statistic.repository.StatisticRepository.class);
        var snapshotRepository = mock(
                com.scrumify.scrumify.application.statistic.repository.SprintCompletionSnapshotRepository.class);
        var handler = new UpdateSprintStatusCommandHandler(
                currentUserService, projectRepository, sprintRepository, pbiRepository,
                memberRepository, retrospectiveRepository, submissionRepository,
                statisticRepository, snapshotRepository);

        Sprint planned = buildSprint("SCRUM-20", "Sprint 1", SprintStatus.PLANNED);
        when(sprintRepository.findByIdAndProjectIdWithCreator(planned.getId(), project.getId()))
                .thenReturn(Optional.of(planned));
        when(sprintRepository.findActiveByProjectId(project.getId()))
                .thenReturn(Optional.of(buildSprint("SCRUM-19", "Other", SprintStatus.ACTIVE)));

        assertThatThrownBy(() -> handler.handle(
                new UpdateSprintStatusCommand(project.getId(), planned.getId(), SprintStatusAction.START)))
                .isInstanceOf(SprintActiveAlreadyExistsException.class);

        when(sprintRepository.findActiveByProjectId(project.getId())).thenReturn(Optional.empty());
        SprintStatusResult started = handler.handle(
                new UpdateSprintStatusCommand(project.getId(), planned.getId(), SprintStatusAction.START));
        assertThat(started.sprint().status()).isEqualTo("ACTIVE");
        assertThat(started.donePbis()).isNull();

        assertThatThrownBy(() -> handler.handle(
                new UpdateSprintStatusCommand(project.getId(), planned.getId(), SprintStatusAction.START)))
                .isInstanceOf(SprintInvalidStatusTransitionException.class);

        // Blocked when not all members submitted retrospective reflections
        when(memberRepository.countByProjectId(project.getId())).thenReturn(2L);
        var retro = new SprintRetrospective();
        retro.setProject(project);
        retro.setSprint(planned);
        when(retrospectiveRepository.findBySprintId(planned.getId())).thenReturn(Optional.of(retro));
        when(submissionRepository.countByRetrospectiveId(retro.getId())).thenReturn(1L);
        assertThatThrownBy(() -> handler.handle(
                new UpdateSprintStatusCommand(project.getId(), planned.getId(), SprintStatusAction.COMPLETE)))
                .isInstanceOf(RetrospectiveInvalidStateException.class);

        // Allowed once all members submitted
        when(submissionRepository.countByRetrospectiveId(retro.getId())).thenReturn(2L);

        Pbi donePbi = buildPbi("SCRUM-1", PbiStatus.DONE, 5, planned);
        Pbi todoPbi = buildPbi("SCRUM-2", PbiStatus.TODO, 3, planned);
        when(pbiRepository.findActiveBySprintId(planned.getId())).thenReturn(List.of(donePbi, todoPbi));

        SprintStatusResult completed = handler.handle(
                new UpdateSprintStatusCommand(project.getId(), planned.getId(), SprintStatusAction.COMPLETE));
        assertThat(completed.sprint().status()).isEqualTo("COMPLETED");
        assertThat(completed.sprint().completedAt()).isNotNull();
        assertThat(completed.donePbis()).hasSize(1);
        assertThat(completed.donePbis().get(0).code()).isEqualTo("SCRUM-1");
        assertThat(completed.donePbis().get(0).isLocked()).isTrue();
        assertThat(completed.donePbis().get(0).lockedAt()).isNotNull();
        assertThat(completed.unfinishedPbis()).hasSize(1);
        assertThat(completed.unfinishedPbis().get(0).sprint()).isNull();
        assertThat(completed.unfinishedPbis().get(0).isLocked()).isFalse();
        assertThat(todoPbi.getSprint()).isNull();
        verify(pbiRepository).saveAll(List.of(donePbi, todoPbi));
        verify(sprintPbiRepository, never()).deleteAll(any());
    }

    private Sprint buildSprint(String code, String name, SprintStatus status) {
        Sprint sprint = new Sprint();
        sprint.setProject(project);
        sprint.setCreatedBy(creator);
        sprint.setCode(code);
        sprint.setName(name);
        sprint.setStatus(status);
        return sprint;
    }

    private Pbi buildPbi(String code, PbiStatus status, Integer storyPoints, Sprint sprint) {
        Pbi pbi = new Pbi();
        pbi.setBacklog(backlog);
        pbi.setCreatedBy(creator);
        pbi.setCode(code);
        pbi.setTitle("Title " + code);
        pbi.setStatus(status);
        pbi.setPriority(PbiPriority.MEDIUM);
        pbi.setStoryPoints(storyPoints);
        pbi.setSprint(sprint);
        return pbi;
    }
}
