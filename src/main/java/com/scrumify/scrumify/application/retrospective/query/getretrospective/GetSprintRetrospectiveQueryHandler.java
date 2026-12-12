package com.scrumify.scrumify.application.retrospective.query.getretrospective;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.retrospective.model.ActionItemResult;
import com.scrumify.scrumify.application.retrospective.model.PreviousRetroSummaryResult;
import com.scrumify.scrumify.application.retrospective.model.RetrospectiveImprovementResult;
import com.scrumify.scrumify.application.retrospective.model.RetrospectiveItemResult;
import com.scrumify.scrumify.application.retrospective.model.SubmissionProgressResult;
import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveActionItemRepository;
import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveItemRepository;
import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveSubmissionRepository;
import com.scrumify.scrumify.application.retrospective.repository.SprintRetrospectiveRepository;
import com.scrumify.scrumify.application.retrospective.support.RetrospectiveAccessGuard;
import com.scrumify.scrumify.domain.entity.member.Member;
import com.scrumify.scrumify.domain.entity.member.MemberRole;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveItem;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveItemCategory;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveStatus;
import com.scrumify.scrumify.domain.entity.retrospective.SprintRetrospective;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;
import com.scrumify.scrumify.domain.entity.sprint.SprintStatus;
import com.scrumify.scrumify.domain.exception.RetrospectiveInvalidStateException;

@Service
public class GetSprintRetrospectiveQueryHandler {
    private final RetrospectiveAccessGuard accessGuard;
    private final SprintRetrospectiveRepository retrospectiveRepository;
    private final RetrospectiveSubmissionRepository submissionRepository;
    private final RetrospectiveItemRepository itemRepository;
    private final RetrospectiveActionItemRepository actionItemRepository;

    public GetSprintRetrospectiveQueryHandler(
            RetrospectiveAccessGuard accessGuard,
            SprintRetrospectiveRepository retrospectiveRepository,
            RetrospectiveSubmissionRepository submissionRepository,
            RetrospectiveItemRepository itemRepository,
            RetrospectiveActionItemRepository actionItemRepository) {
        this.accessGuard = accessGuard;
        this.retrospectiveRepository = retrospectiveRepository;
        this.submissionRepository = submissionRepository;
        this.itemRepository = itemRepository;
        this.actionItemRepository = actionItemRepository;
    }

    @Transactional
    public SprintRetrospectiveResult handle(GetSprintRetrospectiveQuery query) {
        UUID userId = accessGuard.requireCurrentUserId();
        Member member = accessGuard.requireProjectMember(query.projectId(), userId);
        Sprint sprint = accessGuard.requireSprintInProject(query.sprintId(), query.projectId());

        if (sprint.getStatus() == SprintStatus.PLANNED) {
            throw new RetrospectiveInvalidStateException(
                    "Retrospective is only available for ACTIVE or COMPLETED Sprints");
        }

        SprintRetrospective retro = retrospectiveRepository.findBySprintId(sprint.getId())
                .orElseGet(() -> {
                    var created = new SprintRetrospective();
                    created.setProject(sprint.getProject());
                    created.setSprint(sprint);
                    return retrospectiveRepository.save(created);
                });

        SubmissionProgressResult progress = accessGuard.buildSubmissionProgress(query.projectId(), retro.getId());
        boolean hasSubmitted = submissionRepository.existsByRetrospectiveIdAndUserId(retro.getId(), userId);

        List<RetrospectiveItemResult> wentWellItems = List.of();
        List<RetrospectiveImprovementResult> needsImprovementItems = List.of();

        boolean canViewAnonymousItems = member.getRole() == MemberRole.OWNER
                && (progress.allSubmitted() || retro.getStatus() == RetrospectiveStatus.COMPLETED);
        if (canViewAnonymousItems) {
            List<RetrospectiveItem> activeItems = itemRepository.findActiveByRetrospectiveIdOrderByIdAsc(retro.getId());
            Map<UUID, List<ActionItemResult>> actionItemsByImprovementId = loadActionItemsGrouped(retro.getId());

            List<RetrospectiveItemResult> wentWell = new ArrayList<>();
            List<RetrospectiveImprovementResult> improvements = new ArrayList<>();
            for (RetrospectiveItem item : activeItems) {
                if (item.getCategory() == RetrospectiveItemCategory.WENT_WELL) {
                    wentWell.add(new RetrospectiveItemResult(
                            item.getId(), item.getCategory().name(), item.getContent()));
                } else {
                    improvements.add(new RetrospectiveImprovementResult(
                            item.getId(),
                            item.getContent(),
                            actionItemsByImprovementId.getOrDefault(item.getId(), List.of())));
                }
            }
            wentWellItems = wentWell;
            needsImprovementItems = improvements;
        }

        PreviousRetroSummaryResult previousRetro = loadPreviousRetro(query.projectId(), sprint.getId());

        return new SprintRetrospectiveResult(
                retro.getId(),
                query.projectId(),
                sprint.getId(),
                sprint.getName(),
                retro.getStatus().name(),
                progress,
                hasSubmitted,
                wentWellItems,
                needsImprovementItems,
                previousRetro,
                retro.getCompletedAt());
    }

    private PreviousRetroSummaryResult loadPreviousRetro(UUID projectId, UUID currentSprintId) {
        return retrospectiveRepository.findLatestCompletedBeforeSprint(projectId, currentSprintId)
                .map(prevRetro -> {
                    List<RetrospectiveItem> improvements = itemRepository
                            .findActiveByRetrospectiveIdAndCategoryOrderByIdAsc(
                                    prevRetro.getId(), RetrospectiveItemCategory.NEEDS_IMPROVEMENT);
                    Map<UUID, List<ActionItemResult>> actionItemsByImprovementId =
                            loadActionItemsGrouped(prevRetro.getId());
                    List<RetrospectiveImprovementResult> improvementResults = improvements.stream()
                            .map(item -> new RetrospectiveImprovementResult(
                                    item.getId(),
                                    item.getContent(),
                                    actionItemsByImprovementId.getOrDefault(item.getId(), List.of())))
                            .toList();
                    return new PreviousRetroSummaryResult(
                            prevRetro.getSprint().getId(),
                            prevRetro.getSprint().getName(),
                            improvementResults);
                })
                .orElse(null);
    }

    private Map<UUID, List<ActionItemResult>> loadActionItemsGrouped(UUID retrospectiveId) {
        return actionItemRepository.findByRetrospectiveIdOrderByCreatedAtAsc(retrospectiveId).stream()
                .collect(Collectors.groupingBy(
                        a -> a.getImprovementItem().getId(),
                        Collectors.mapping(ActionItemResult::from, Collectors.toList())));
    }
}
