package com.scrumify.scrumify.api.mapper;

import java.util.UUID;

import com.scrumify.scrumify.api.dto.request.retrospective.CreateActionItemRequest;
import com.scrumify.scrumify.api.dto.request.retrospective.SubmitReflectionRequest;
import com.scrumify.scrumify.api.dto.request.retrospective.UpdateActionItemStatusRequest;
import com.scrumify.scrumify.api.dto.response.retrospective.ActionItemGroupListResponse;
import com.scrumify.scrumify.api.dto.response.retrospective.ActionItemResponse;
import com.scrumify.scrumify.api.dto.response.retrospective.PreviousRetroSummaryResponse;
import com.scrumify.scrumify.api.dto.response.retrospective.RetrospectiveImprovementResponse;
import com.scrumify.scrumify.api.dto.response.retrospective.RetrospectiveItemResponse;
import com.scrumify.scrumify.api.dto.response.retrospective.RetrospectiveStatusResponse;
import com.scrumify.scrumify.api.dto.response.retrospective.SprintRetrospectiveResponse;
import com.scrumify.scrumify.api.dto.response.retrospective.SubmissionProgressResponse;
import com.scrumify.scrumify.api.dto.response.retrospective.SubmitReflectionResponse;
import com.scrumify.scrumify.api.dto.response.retrospective.UserSummaryResponse;
import com.scrumify.scrumify.application.retrospective.command.completeretrospective.CompleteRetrospectiveCommand;
import com.scrumify.scrumify.application.retrospective.command.completeretrospective.RetrospectiveStatusResult;
import com.scrumify.scrumify.application.retrospective.command.createactionitem.CreateActionItemCommand;
import com.scrumify.scrumify.application.retrospective.command.removeactionitem.RemoveActionItemCommand;
import com.scrumify.scrumify.application.retrospective.command.removereflectionitem.RemoveReflectionItemCommand;
import com.scrumify.scrumify.application.retrospective.command.submitreflection.SubmitReflectionCommand;
import com.scrumify.scrumify.application.retrospective.command.submitreflection.SubmitReflectionResult;
import com.scrumify.scrumify.application.retrospective.command.updateactionitemstatus.UpdateActionItemStatusCommand;
import com.scrumify.scrumify.application.retrospective.model.ActionItemResult;
import com.scrumify.scrumify.application.retrospective.model.PreviousRetroSummaryResult;
import com.scrumify.scrumify.application.retrospective.model.RetrospectiveImprovementResult;
import com.scrumify.scrumify.application.retrospective.model.SubmissionProgressResult;
import com.scrumify.scrumify.application.retrospective.query.getretrospective.GetSprintRetrospectiveQuery;
import com.scrumify.scrumify.application.retrospective.query.getretrospective.SprintRetrospectiveResult;
import com.scrumify.scrumify.application.retrospective.query.listactionitems.ActionItemGroupListResult;
import com.scrumify.scrumify.application.retrospective.query.listactionitems.ListActionItemsQuery;
import com.scrumify.scrumify.domain.entity.retrospective.ActionItemStatus;

public final class RetrospectiveMapper {
    private RetrospectiveMapper() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static GetSprintRetrospectiveQuery toGetQuery(UUID projectId, UUID sprintId) {
        return new GetSprintRetrospectiveQuery(projectId, sprintId);
    }

    public static SubmitReflectionCommand toSubmitCommand(
            UUID projectId, UUID sprintId, SubmitReflectionRequest request) {
        return new SubmitReflectionCommand(
                projectId, sprintId, request.wentWell(), request.needsImprovement());
    }

    public static RemoveReflectionItemCommand toRemoveItemCommand(
            UUID projectId, UUID sprintId, UUID itemId) {
        return new RemoveReflectionItemCommand(projectId, sprintId, itemId);
    }

    public static CreateActionItemCommand toCreateActionItemCommand(
            UUID projectId, UUID sprintId, UUID itemId, CreateActionItemRequest request) {
        return new CreateActionItemCommand(
                projectId,
                sprintId,
                itemId,
                request.title(),
                request.description(),
                request.assigneeId(),
                request.dueDate());
    }

    public static RemoveActionItemCommand toRemoveActionItemCommand(
            UUID projectId, UUID sprintId, UUID actionItemId) {
        return new RemoveActionItemCommand(projectId, sprintId, actionItemId);
    }

    public static CompleteRetrospectiveCommand toCompleteCommand(UUID projectId, UUID sprintId) {
        return new CompleteRetrospectiveCommand(projectId, sprintId);
    }

    public static ListActionItemsQuery toListActionItemsQuery(UUID projectId, String status) {
        return new ListActionItemsQuery(projectId, status);
    }

    public static UpdateActionItemStatusCommand toUpdateActionItemStatusCommand(
            UUID projectId, UUID actionItemId, UpdateActionItemStatusRequest request) {
        return new UpdateActionItemStatusCommand(
                projectId, actionItemId, ActionItemStatus.valueOf(request.status()));
    }

    public static SprintRetrospectiveResponse toSprintRetrospectiveResponse(SprintRetrospectiveResult result) {
        return new SprintRetrospectiveResponse(
                result.id(),
                result.projectId(),
                result.sprintId(),
                result.sprintName(),
                result.status(),
                toProgressResponse(result.submissionProgress()),
                result.hasCurrentUserSubmitted(),
                result.wentWellItems().stream()
                        .map(i -> new RetrospectiveItemResponse(i.id(), i.category(), i.content()))
                        .toList(),
                result.needsImprovementItems().stream()
                        .map(RetrospectiveMapper::toImprovementResponse)
                        .toList(),
                toPreviousRetroResponse(result.previousRetro()),
                result.completedAt());
    }

    public static SubmitReflectionResponse toSubmitReflectionResponse(SubmitReflectionResult result) {
        return new SubmitReflectionResponse(
                result.retrospectiveId(),
                result.status(),
                toProgressResponse(result.submissionProgress()),
                result.submittedAt());
    }

    public static RetrospectiveStatusResponse toStatusResponse(RetrospectiveStatusResult result) {
        return new RetrospectiveStatusResponse(
                result.id(),
                result.status(),
                result.completedAt());
    }

    public static ActionItemResponse toActionItemResponse(ActionItemResult result) {
        return new ActionItemResponse(
                result.id(),
                result.title(),
                result.description(),
                new UserSummaryResponse(result.assignee().id(), result.assignee().name()),
                result.dueDate(),
                result.status(),
                result.completedAt(),
                result.createdAt(),
                result.updatedAt());
    }

    public static ActionItemGroupListResponse toActionItemGroupListResponse(ActionItemGroupListResult result) {
        var counts = new ActionItemGroupListResponse.ActionItemCounts(
                result.counts().all(),
                result.counts().open(),
                result.counts().done());
        var groups = result.groups().stream()
                .map(g -> new ActionItemGroupListResponse.ActionItemGroup(
                        g.improvementItemId(),
                        g.improvementContent(),
                        g.sprintId(),
                        g.sprintName(),
                        g.actionItems().stream().map(RetrospectiveMapper::toActionItemResponse).toList()))
                .toList();
        return new ActionItemGroupListResponse(counts, groups);
    }

    private static SubmissionProgressResponse toProgressResponse(SubmissionProgressResult p) {
        return new SubmissionProgressResponse(p.submittedCount(), p.totalMembersCount(), p.allSubmitted());
    }

    private static RetrospectiveImprovementResponse toImprovementResponse(RetrospectiveImprovementResult r) {
        return new RetrospectiveImprovementResponse(
                r.id(),
                r.content(),
                r.actionItems().stream().map(RetrospectiveMapper::toActionItemResponse).toList());
    }

    private static PreviousRetroSummaryResponse toPreviousRetroResponse(PreviousRetroSummaryResult prev) {
        if (prev == null) {
            return null;
        }
        return new PreviousRetroSummaryResponse(
                prev.sprintId(),
                prev.sprintName(),
                prev.needsImprovementItems().stream()
                        .map(RetrospectiveMapper::toImprovementResponse)
                        .toList());
    }
}
