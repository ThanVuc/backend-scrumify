package com.scrumify.scrumify.application.retrospective.query.listactionitems;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.scrumify.scrumify.application.retrospective.model.ActionItemResult;
import com.scrumify.scrumify.application.retrospective.query.listactionitems.ActionItemGroupListResult.ActionItemCountsResult;
import com.scrumify.scrumify.application.retrospective.query.listactionitems.ActionItemGroupListResult.ActionItemGroupResult;
import com.scrumify.scrumify.application.retrospective.repository.RetrospectiveActionItemRepository;
import com.scrumify.scrumify.application.retrospective.support.RetrospectiveAccessGuard;
import com.scrumify.scrumify.domain.entity.retrospective.ActionItemStatus;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveActionItem;
import com.scrumify.scrumify.domain.entity.retrospective.RetrospectiveItem;
import com.scrumify.scrumify.domain.entity.sprint.Sprint;

@Service
public class ListActionItemsQueryHandler {
    private final RetrospectiveAccessGuard accessGuard;
    private final RetrospectiveActionItemRepository actionItemRepository;

    public ListActionItemsQueryHandler(
            RetrospectiveAccessGuard accessGuard,
            RetrospectiveActionItemRepository actionItemRepository) {
        this.accessGuard = accessGuard;
        this.actionItemRepository = actionItemRepository;
    }

    @Transactional(readOnly = true)
    public ActionItemGroupListResult handle(ListActionItemsQuery query) {
        UUID userId = accessGuard.requireCurrentUserId();
        accessGuard.requireProjectMember(query.projectId(), userId);

        List<RetrospectiveActionItem> allItems = actionItemRepository
                .findByProjectIdOrderByCreatedAtAsc(query.projectId());

        int openCount = 0;
        int doneCount = 0;
        for (RetrospectiveActionItem item : allItems) {
            if (item.getStatus() == ActionItemStatus.OPEN) {
                openCount++;
            } else if (item.getStatus() == ActionItemStatus.DONE) {
                doneCount++;
            }
        }
        var counts = new ActionItemCountsResult(allItems.size(), openCount, doneCount);

        ActionItemStatus filterStatus = (query.status() == null || "ALL".equalsIgnoreCase(query.status()))
                ? null
                : ActionItemStatus.valueOf(query.status().toUpperCase());

        Map<UUID, GroupAccumulator> grouped = new LinkedHashMap<>();
        for (RetrospectiveActionItem item : allItems) {
            if (filterStatus != null && item.getStatus() != filterStatus) {
                continue;
            }
            RetrospectiveItem improvement = item.getImprovementItem();
            Sprint sprint = item.getRetrospective().getSprint();
            grouped.computeIfAbsent(
                    improvement.getId(),
                    id -> new GroupAccumulator(
                            improvement.getId(),
                            improvement.getContent(),
                            sprint.getId(),
                            sprint.getName()))
                    .actionItems.add(ActionItemResult.from(item));
        }

        List<ActionItemGroupResult> groups = grouped.values().stream()
                .map(g -> new ActionItemGroupResult(
                        g.improvementItemId,
                        g.improvementContent,
                        g.sprintId,
                        g.sprintName,
                        g.actionItems))
                .toList();

        return new ActionItemGroupListResult(counts, groups);
    }

    private static final class GroupAccumulator {
        final UUID improvementItemId;
        final String improvementContent;
        final UUID sprintId;
        final String sprintName;
        final List<ActionItemResult> actionItems = new ArrayList<>();

        GroupAccumulator(UUID improvementItemId, String improvementContent, UUID sprintId, String sprintName) {
            this.improvementItemId = improvementItemId;
            this.improvementContent = improvementContent;
            this.sprintId = sprintId;
            this.sprintName = sprintName;
        }
    }
}
