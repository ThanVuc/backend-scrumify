package com.scrumify.scrumify.application.retrospective;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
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
import com.scrumify.scrumify.application.retrospective.command.completeretrospective.CompleteRetrospectiveCommand;
import com.scrumify.scrumify.application.retrospective.command.completeretrospective.CompleteRetrospectiveCommandHandler;
import com.scrumify.scrumify.application.retrospective.command.completeretrospective.RetrospectiveStatusResult;
import com.scrumify.scrumify.application.retrospective.command.createactionitem.CreateActionItemCommand;
import com.scrumify.scrumify.application.retrospective.command.createactionitem.CreateActionItemCommandHandler;
import com.scrumify.scrumify.application.retrospective.command.removeactionitem.RemoveActionItemCommand;
import com.scrumify.scrumify.application.retrospective.command.removeactionitem.RemoveActionItemCommandHandler;
import com.scrumify.scrumify.application.retrospective.command.removereflectionitem.RemoveReflectionItemCommand;
import com.scrumify.scrumify.application.retrospective.command.removereflectionitem.RemoveReflectionItemCommandHandler;
import com.scrumify.scrumify.application.retrospective.command.submitreflection.SubmitReflectionCommand;
import com.scrumify.scrumify.application.retrospective.command.submitreflection.SubmitReflectionCommandHandler;
import com.scrumify.scrumify.application.retrospective.command.submitreflection.SubmitReflectionResult;
import com.scrumify.scrumify.application.retrospective.command.updateactionitemstatus.UpdateActionItemStatusCommand;
import com.scrumify.scrumify.application.retrospective.command.updateactionitemstatus.UpdateActionItemStatusCommandHandler;
import com.scrumify.scrumify.application.retrospective.model.ActionItemResult;
import com.scrumify.scrumify.application.retrospective.query.getretrospective.GetSprintRetrospectiveQuery;
import com.scrumify.scrumify.application.retrospective.query.getretrospective.GetSprintRetrospectiveQueryHandler;
import com.scrumify.scrumify.application.retrospective.query.getretrospective.SprintRetrospectiveResult;
import com.scrumify.scrumify.application.retrospective.query.listactionitems.ActionItemGroupListResult;
import com.scrumify.scrumify.application.retrospective.query.listactionitems.ListActionItemsQuery;
import com.scrumify.scrumify.application.retrospective.query.listactionitems.ListActionItemsQueryHandler;
import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveActionItemRepository;
import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveItemRepository;
import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveSubmissionRepository;
import com.scrumify.scrumify.application.retrospective.repository.SprintRetrospectiveRepository;
import com.scrumify.scrumify.application.retrospective.support.RetrospectiveAccessGuard;
import com.scrumify.scrumify.application.scrum.repository.MemberRepository;
import com.scrumify.scrumify.application.scrum.repository.ProjectRepository;
import com.scrumify.scrumify.application.scrum.repository.SprintRepository;
import com.scrumify.scrumify.domain.entity.member.Member;
import com.scrumify.scrumify.domain.entity.member.MemberRole;
import com.scrumify.scrumify.domain.entity.project.Project;
import com.scrumify.scrumify.domain.entity.retrospective.ActionItemStatus;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveActionItem;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveItem;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveItemCategory;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveStatus;
import com.scrumify.scrumify.domain.entity.retrospective.SprintRetrospective;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.entity.user.User;
import com.scrumify.scrumify.domain.entity.user.UserRole;
import com.scrumify.scrumify.domain.entity.user.UserStatus;
import com.scrumify.scrumify.domain.exception.RetrospectiveAlreadySubmittedException;
import com.scrumify.scrumify.domain.exception.RetrospectiveForbiddenException;
import com.scrumify.scrumify.domain.exception.RetrospectiveInvalidStateException;

class RetrospectiveHandlersTests {

    private CurrentUserService currentUserService;
    private UserRepository userRepository;
    private ProjectRepository projectRepository;
    private MemberRepository memberRepository;
    private SprintRepository sprintRepository;
    private SprintRetrospectiveRepository retrospectiveRepository;
    private RetrospectiveSubmissionRepository submissionRepository;
    private RetrospectiveItemRepository itemRepository;
    private RetrospectiveActionItemRepository actionItemRepository;
    private RetrospectiveAccessGuard accessGuard;

    private User ownerUser;
    private User memberUser;
    private Project project;
    private Member ownerMember;
    private Member normalMember;
    private Sprint activeSprint;
    private SprintRetrospective retrospective;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        userRepository = mock(UserRepository.class);
        projectRepository = mock(ProjectRepository.class);
        memberRepository = mock(MemberRepository.class);
        sprintRepository = mock(SprintRepository.class);
        retrospectiveRepository = mock(SprintRetrospectiveRepository.class);
        submissionRepository = mock(RetrospectiveSubmissionRepository.class);
        itemRepository = mock(RetrospectiveItemRepository.class);
        actionItemRepository = mock(RetrospectiveActionItemRepository.class);
        accessGuard = new RetrospectiveAccessGuard(
                currentUserService, projectRepository, memberRepository, sprintRepository, submissionRepository);

        ownerUser = new User("Owner", "owner@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        memberUser = new User("Dev", "dev@example.com", "hash", UserRole.MEMBER, UserStatus.ACTIVE, null);
        project = new Project(ownerUser, "Scrumify", "SCRUM", "desc");

        ownerMember = new Member();
        ownerMember.setProject(project);
        ownerMember.setUser(ownerUser);
        ownerMember.setRole(MemberRole.OWNER);

        normalMember = new Member();
        normalMember.setProject(project);
        normalMember.setUser(memberUser);
        normalMember.setRole(MemberRole.MEMBER);

        activeSprint = new Sprint();
        activeSprint.setProject(project);
        activeSprint.setCreatedBy(ownerUser);
        activeSprint.setCode("SPR-4");
        activeSprint.setName("Sprint 4");
        activeSprint.setStatus(SprintStatus.ACTIVE);

        retrospective = new SprintRetrospective();
        retrospective.setProject(project);
        retrospective.setSprint(activeSprint);

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(ownerUser.getId(), ownerUser.getFullName(), ownerUser.getEmail(), "MEMBER"));
        when(userRepository.findById(ownerUser.getId())).thenReturn(Optional.of(ownerUser));
        when(userRepository.findById(memberUser.getId())).thenReturn(Optional.of(memberUser));
        when(projectRepository.findById(project.getId())).thenReturn(Optional.of(project));
        when(memberRepository.findByProjectIdAndUserId(project.getId(), ownerUser.getId()))
                .thenReturn(Optional.of(ownerMember));
        when(memberRepository.findByProjectIdAndUserId(project.getId(), memberUser.getId()))
                .thenReturn(Optional.of(normalMember));
        when(memberRepository.existsByProjectIdAndUserId(project.getId(), memberUser.getId())).thenReturn(true);
        when(memberRepository.countByProjectId(project.getId())).thenReturn(2L);
        when(sprintRepository.findByIdAndProjectId(activeSprint.getId(), project.getId()))
                .thenReturn(Optional.of(activeSprint));
        when(retrospectiveRepository.findBySprintId(activeSprint.getId())).thenReturn(Optional.of(retrospective));
        when(retrospectiveRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(submissionRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(itemRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(itemRepository.saveAll(any())).thenAnswer(i -> i.getArgument(0));
        when(actionItemRepository.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void getRetrospective_enforcesRoleAndSubmissionGateAndLoadsPreviousRetro() {
        var handler = new GetSprintRetrospectiveQueryHandler(
                accessGuard, retrospectiveRepository, submissionRepository, itemRepository, actionItemRepository);

        Sprint planned = new Sprint();
        planned.setProject(project);
        planned.setStatus(SprintStatus.PLANNED);
        when(sprintRepository.findByIdAndProjectId(planned.getId(), project.getId()))
                .thenReturn(Optional.of(planned));
        assertThatThrownBy(() -> handler.handle(new GetSprintRetrospectiveQuery(project.getId(), planned.getId())))
                .isInstanceOf(RetrospectiveInvalidStateException.class);

        // Not all submitted -> OWNER sees empty items
        when(submissionRepository.countByRetrospectiveId(retrospective.getId())).thenReturn(1L);
        when(submissionRepository.existsByRetrospectiveIdAndUserId(retrospective.getId(), ownerUser.getId()))
                .thenReturn(true);
        when(retrospectiveRepository.findLatestCompletedBeforeSprint(project.getId(), activeSprint.getId()))
                .thenReturn(Optional.empty());

        SprintRetrospectiveResult partialResult = handler.handle(
                new GetSprintRetrospectiveQuery(project.getId(), activeSprint.getId()));
        assertThat(partialResult.submissionProgress().allSubmitted()).isFalse();
        assertThat(partialResult.wentWellItems()).isEmpty();
        assertThat(partialResult.needsImprovementItems()).isEmpty();

        // All submitted -> OWNER sees anonymous items; normal MEMBER still sees empty items
        when(submissionRepository.countByRetrospectiveId(retrospective.getId())).thenReturn(2L);
        var well = new RetrospectiveItem();
        well.setRetrospective(retrospective);
        well.setCategory(RetrospectiveItemCategory.WENT_WELL);
        well.setContent("Fast PR reviews");
        var improve = new RetrospectiveItem();
        improve.setRetrospective(retrospective);
        improve.setCategory(RetrospectiveItemCategory.NEEDS_IMPROVEMENT);
        improve.setContent("Missing estimates");
        when(itemRepository.findActiveByRetrospectiveIdOrderByIdAsc(retrospective.getId()))
                .thenReturn(List.of(well, improve));
        when(actionItemRepository.findByRetrospectiveIdOrderByCreatedAtAsc(retrospective.getId()))
                .thenReturn(List.of());

        SprintRetrospectiveResult ownerReady = handler.handle(
                new GetSprintRetrospectiveQuery(project.getId(), activeSprint.getId()));
        assertThat(ownerReady.submissionProgress().allSubmitted()).isTrue();
        assertThat(ownerReady.wentWellItems()).hasSize(1);
        assertThat(ownerReady.needsImprovementItems()).hasSize(1);

        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(memberUser.getId(), memberUser.getFullName(), memberUser.getEmail(), "MEMBER"));
        SprintRetrospectiveResult memberResult = handler.handle(
                new GetSprintRetrospectiveQuery(project.getId(), activeSprint.getId()));
        assertThat(memberResult.wentWellItems()).isEmpty();
        assertThat(memberResult.needsImprovementItems()).isEmpty();
    }

    @Test
    void submitReflection_savesAnonymousItemsAndRejectsDuplicates() {
        var handler = new SubmitReflectionCommandHandler(
                accessGuard, userRepository, retrospectiveRepository, submissionRepository, itemRepository);

        when(submissionRepository.existsByRetrospectiveIdAndUserId(retrospective.getId(), ownerUser.getId()))
                .thenReturn(false);
        when(submissionRepository.countByRetrospectiveId(retrospective.getId())).thenReturn(1L);

        SubmitReflectionResult result = handler.handle(new SubmitReflectionCommand(
                project.getId(), activeSprint.getId(),
                List.of("Good teamwork"), List.of("Better planning")));
        assertThat(result.status()).isEqualTo("COLLECTING");
        assertThat(result.submissionProgress().submittedCount()).isEqualTo(1);
        verify(itemRepository).saveAll(any());

        when(submissionRepository.existsByRetrospectiveIdAndUserId(retrospective.getId(), ownerUser.getId()))
                .thenReturn(true);
        assertThatThrownBy(() -> handler.handle(new SubmitReflectionCommand(
                project.getId(), activeSprint.getId(),
                List.of("Again"), List.of("Again"))))
                .isInstanceOf(RetrospectiveAlreadySubmittedException.class);

        // COMPLETED sprint is allowed while retro is COLLECTING
        Sprint completedSprint = new Sprint();
        completedSprint.setProject(project);
        completedSprint.setStatus(SprintStatus.COMPLETED);
        var completedRetro = new SprintRetrospective();
        completedRetro.setProject(project);
        completedRetro.setSprint(completedSprint);
        when(sprintRepository.findByIdAndProjectId(completedSprint.getId(), project.getId()))
                .thenReturn(Optional.of(completedSprint));
        when(retrospectiveRepository.findBySprintId(completedSprint.getId()))
                .thenReturn(Optional.of(completedRetro));
        when(submissionRepository.existsByRetrospectiveIdAndUserId(completedRetro.getId(), ownerUser.getId()))
                .thenReturn(false);
        when(submissionRepository.countByRetrospectiveId(completedRetro.getId())).thenReturn(1L);

        SubmitReflectionResult completedSprintResult = handler.handle(new SubmitReflectionCommand(
                project.getId(), completedSprint.getId(),
                List.of("Smooth release"), List.of("More tests")));
        assertThat(completedSprintResult.status()).isEqualTo("COLLECTING");

        // PLANNED sprint is rejected
        Sprint plannedSprint = new Sprint();
        plannedSprint.setProject(project);
        plannedSprint.setStatus(SprintStatus.PLANNED);
        when(sprintRepository.findByIdAndProjectId(plannedSprint.getId(), project.getId()))
                .thenReturn(Optional.of(plannedSprint));
        assertThatThrownBy(() -> handler.handle(new SubmitReflectionCommand(
                project.getId(), plannedSprint.getId(),
                List.of("Good"), List.of("Bad"))))
                .isInstanceOf(RetrospectiveInvalidStateException.class);
    }

    @Test
    void wizardActions_enforceOwnerAndManageItemsAndActionItems() {
        var removeItemHandler = new RemoveReflectionItemCommandHandler(
                accessGuard, retrospectiveRepository, itemRepository, actionItemRepository);
        var createActionHandler = new CreateActionItemCommandHandler(
                accessGuard, retrospectiveRepository, itemRepository,
                actionItemRepository, memberRepository, userRepository);
        var removeActionHandler = new RemoveActionItemCommandHandler(
                accessGuard, retrospectiveRepository, actionItemRepository);
        var completeHandler = new CompleteRetrospectiveCommandHandler(accessGuard, retrospectiveRepository);

        when(submissionRepository.countByRetrospectiveId(retrospective.getId())).thenReturn(2L);

        var improveItem = new RetrospectiveItem();
        improveItem.setRetrospective(retrospective);
        improveItem.setCategory(RetrospectiveItemCategory.NEEDS_IMPROVEMENT);
        improveItem.setContent("Late PRs");
        when(itemRepository.findByIdAndRetrospectiveId(improveItem.getId(), retrospective.getId()))
                .thenReturn(Optional.of(improveItem));

        // Non-OWNER forbidden
        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(memberUser.getId(), memberUser.getFullName(), memberUser.getEmail(), "MEMBER"));
        assertThatThrownBy(() -> createActionHandler.handle(new CreateActionItemCommand(
                project.getId(), activeSprint.getId(), improveItem.getId(),
                "Set SLA", null, memberUser.getId(), null)))
                .isInstanceOf(RetrospectiveForbiddenException.class);

        // OWNER creates and removes ActionItem, dismisses item, completes retro
        when(currentUserService.getCurrentUser())
                .thenReturn(new JwtClaim(ownerUser.getId(), ownerUser.getFullName(), ownerUser.getEmail(), "MEMBER"));
        ActionItemResult created = createActionHandler.handle(new CreateActionItemCommand(
                project.getId(), activeSprint.getId(), improveItem.getId(),
                "Set 24h PR SLA", "Details", memberUser.getId(), LocalDate.of(2026, 12, 20)));
        assertThat(created.status()).isEqualTo("OPEN");
        assertThat(created.assignee().id()).isEqualTo(memberUser.getId());

        var actionEntity = new RetrospectiveActionItem();
        actionEntity.setRetrospective(retrospective);
        actionEntity.setImprovementItem(improveItem);
        actionEntity.setTitle("Set 24h PR SLA");
        actionEntity.setAssignee(memberUser);
        when(actionItemRepository.findByIdAndRetrospectiveId(actionEntity.getId(), retrospective.getId()))
                .thenReturn(Optional.of(actionEntity));
        removeActionHandler.handle(new RemoveActionItemCommand(
                project.getId(), activeSprint.getId(), actionEntity.getId()));
        verify(actionItemRepository).delete(actionEntity);

        removeItemHandler.handle(new RemoveReflectionItemCommand(
                project.getId(), activeSprint.getId(), improveItem.getId()));
        assertThat(improveItem.isDismissed()).isTrue();
        verify(actionItemRepository).deleteByImprovementItemId(improveItem.getId());

        RetrospectiveStatusResult completed = completeHandler.handle(
                new CompleteRetrospectiveCommand(project.getId(), activeSprint.getId()));
        assertThat(completed.status()).isEqualTo(RetrospectiveStatus.COMPLETED.name());
        assertThat(completed.completedAt()).isNotNull();
    }

    @Test
    void actionItemsFollowUp_listsGroupedCountsAndTogglesStatus() {
        var listHandler = new ListActionItemsQueryHandler(accessGuard, actionItemRepository);
        var updateHandler = new UpdateActionItemStatusCommandHandler(accessGuard, actionItemRepository);

        var imp1 = new RetrospectiveItem();
        imp1.setRetrospective(retrospective);
        imp1.setCategory(RetrospectiveItemCategory.NEEDS_IMPROVEMENT);
        imp1.setContent("Improvement 1");

        var openItem = new RetrospectiveActionItem();
        openItem.setRetrospective(retrospective);
        openItem.setImprovementItem(imp1);
        openItem.setTitle("Open action");
        openItem.setAssignee(memberUser);
        openItem.setStatus(ActionItemStatus.OPEN);

        var doneItem = new RetrospectiveActionItem();
        doneItem.setRetrospective(retrospective);
        doneItem.setImprovementItem(imp1);
        doneItem.setTitle("Done action");
        doneItem.setAssignee(ownerUser);
        doneItem.setStatus(ActionItemStatus.DONE);

        when(actionItemRepository.findByProjectIdOrderByCreatedAtAsc(project.getId()))
                .thenReturn(List.of(openItem, doneItem));

        ActionItemGroupListResult openFiltered = listHandler.handle(
                new ListActionItemsQuery(project.getId(), "OPEN"));
        assertThat(openFiltered.counts().all()).isEqualTo(2);
        assertThat(openFiltered.counts().open()).isEqualTo(1);
        assertThat(openFiltered.counts().done()).isEqualTo(1);
        assertThat(openFiltered.groups()).hasSize(1);
        assertThat(openFiltered.groups().get(0).actionItems()).hasSize(1);

        when(actionItemRepository.findByIdAndProjectId(openItem.getId(), project.getId()))
                .thenReturn(Optional.of(openItem));
        ActionItemResult markedDone = updateHandler.handle(
                new UpdateActionItemStatusCommand(project.getId(), openItem.getId(), ActionItemStatus.DONE));
        assertThat(markedDone.status()).isEqualTo("DONE");
        assertThat(markedDone.completedAt()).isNotNull();

        ActionItemResult reopened = updateHandler.handle(
                new UpdateActionItemStatusCommand(project.getId(), openItem.getId(), ActionItemStatus.OPEN));
        assertThat(reopened.status()).isEqualTo("OPEN");
        assertThat(reopened.completedAt()).isNull();
    }
}
