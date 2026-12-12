package com.scrumify.scrumify.api.mapper;

import java.util.UUID;

import com.scrumify.scrumify.api.dto.request.pbi.CreatePbiRequest;
import com.scrumify.scrumify.api.dto.request.pbi.UpdatePbiRequest;
import com.scrumify.scrumify.api.dto.response.common.PaginationMeta;
import com.scrumify.scrumify.api.dto.response.pbi.BacklogResponse;
import com.scrumify.scrumify.api.dto.response.pbi.PbiDetailResponse;
import com.scrumify.scrumify.api.dto.response.pbi.PbiLinkItemResponse;
import com.scrumify.scrumify.api.dto.response.pbi.PbiResponse;
import com.scrumify.scrumify.api.dto.response.pbi.TaskResponse;
import com.scrumify.scrumify.application.scrum.command.createpbi.CreatePbiCommand;
import com.scrumify.scrumify.application.scrum.command.updatepbi.UpdatePbiCommand;
import com.scrumify.scrumify.application.scrum.query.detailpbi.PbiDetailResult;
import com.scrumify.scrumify.application.scrum.query.detailpbi.TaskItemResult;
import com.scrumify.scrumify.application.scrum.query.listpbi.BacklogResult;
import com.scrumify.scrumify.application.scrum.query.listpbi.ListPbiQuery;
import com.scrumify.scrumify.application.scrum.query.listpbi.PbiResult;
import com.scrumify.scrumify.domain.entity.pbi.PbiPriority;
import com.scrumify.scrumify.domain.entity.pbi.PbiStatus;

public final class PbiMapper {
    private PbiMapper() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static ListPbiQuery toListPbiQuery(
            UUID projectId,
            String status,
            UUID epicId,
            Boolean unassignedEpic,
            String search,
            Integer page,
            Integer size,
            Boolean pageIgnore) {
        return new ListPbiQuery(
                projectId,
                status == null ? null : PbiStatus.valueOf(status),
                epicId,
                Boolean.TRUE.equals(unassignedEpic),
                search,
                page == null ? 1 : page,
                size == null ? 20 : size,
                Boolean.TRUE.equals(pageIgnore));
    }

    public static CreatePbiCommand toCreatePbiCommand(UUID projectId, CreatePbiRequest request) {
        return new CreatePbiCommand(
                projectId,
                request.title(),
                request.description(),
                request.priority() == null ? null : PbiPriority.valueOf(request.priority()),
                request.storyPoints(),
                request.epicId(),
                request.sprintId());
    }

    public static UpdatePbiCommand toUpdatePbiCommand(UUID pbiId, UpdatePbiRequest request) {
        return new UpdatePbiCommand(
                pbiId,
                request.isTitlePresent(),
                request.getTitle(),
                request.isDescriptionPresent(),
                request.getDescription(),
                request.isPriorityPresent(),
                request.isPriorityPresent() && request.getPriority() != null
                        ? PbiPriority.valueOf(request.getPriority())
                        : null,
                request.isStoryPointsPresent(),
                request.getStoryPoints(),
                request.isEpicIdPresent(),
                request.getEpicId(),
                request.isStatusPresent(),
                request.isStatusPresent() && request.getStatus() != null
                        ? PbiStatus.valueOf(request.getStatus())
                        : null,
                request.isSprintIdPresent(),
                request.getSprintId(),
                request.isLinkedPbiIdsPresent(),
                request.getLinkedPbiIds(),
                request.getMoveToTop(),
                request.getArchived());
    }

    public static BacklogResponse toBacklogResponse(BacklogResult result) {
        var pbis = result.pbis().stream()
                .map(PbiMapper::toPbiResponse)
                .toList();
        return new BacklogResponse(
                result.id(), result.projectId(), pbis, PaginationMeta.from(result.pagination()));
    }

    public static PbiDetailResponse toPbiDetailResponse(PbiDetailResult result) {
        var tasks = result.tasks().stream()
                .map(PbiMapper::toTaskResponse)
                .toList();
        var comments = result.comments().stream()
                .map(CommentMapper::toCommentResponse)
                .toList();
        var linkedPbis = result.linkedPbis().stream()
                .map(link -> new PbiLinkItemResponse(
                        link.id(),
                        link.direction(),
                        new PbiLinkItemResponse.LinkedPbiSummary(
                                link.pbi().id(),
                                link.pbi().code(),
                                link.pbi().title(),
                                link.pbi().status(),
                                link.pbi().isLocked()),
                        link.createdAt()))
                .toList();
        return new PbiDetailResponse(toPbiResponse(result.pbi()), tasks, comments, linkedPbis);
    }

    public static PbiResponse toPbiResponse(PbiResult result) {
        var epic = result.epic() == null
                ? null
                : new PbiResponse.EpicSummary(result.epic().id(), result.epic().name());
        var sprint = toSprintSummary(result.sprint());
        var createdBy = result.createdBy() == null
                ? null
                : new PbiResponse.UserSummary(result.createdBy().id(), result.createdBy().name());
        return new PbiResponse(
                result.id(),
                result.code(),
                result.backlogId(),
                result.epicId(),
                epic,
                sprint,
                result.title(),
                result.description(),
                result.status(),
                result.priority(),
                result.storyPoints(),
                createdBy,
                result.createdAt(),
                result.updatedAt(),
                result.archivedAt(),
                result.isLocked(),
                result.lockedAt());
    }

    public static TaskResponse toTaskResponse(TaskItemResult task) {
        var pbiSummary = new TaskResponse.PbiSummary(task.pbiId(), task.pbiTitle(), task.pbiCode());
        var assignee = task.assigneeId() == null
                ? null
                : new TaskResponse.UserSummary(task.assigneeId(), task.assigneeName());
        var createdBy = task.createdBy() == null
                ? null
                : new TaskResponse.UserSummary(task.createdBy().id(), task.createdBy().name());
        return new TaskResponse(
                task.id(),
                task.code(),
                pbiSummary,
                assignee,
                toSprintSummary(task.sprint()),
                task.title(),
                task.description(),
                task.status(),
                task.isDebt(),
                task.workType(),
                task.startDate(),
                task.dueDate(),
                task.priority(),
                task.estimatedTimeHour(),
                task.loggedHours(),
                createdBy,
                task.createdAt(),
                task.updatedAt(),
                task.archivedAt());
    }

    private static PbiResponse.SprintSummary toSprintSummary(PbiResult.SprintSummaryResult sprint) {
        return sprint == null
                ? null
                : new PbiResponse.SprintSummary(sprint.id(), sprint.name(), sprint.status());
    }
}
