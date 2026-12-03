package com.scrumify.scrumify.api.mapper;

import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.api.dto.request.sprint.AddPbiToSprintRequest;
import com.scrumify.scrumify.api.dto.request.sprint.CreateSprintRequest;
import com.scrumify.scrumify.api.dto.request.sprint.UpdateSprintRequest;
import com.scrumify.scrumify.api.dto.request.sprint.UpdateSprintStatusRequest;
import com.scrumify.scrumify.api.dto.response.pbi.PbiResponse;
import com.scrumify.scrumify.api.dto.response.sprint.SprintDetailResponse;
import com.scrumify.scrumify.api.dto.response.sprint.SprintListResponse;
import com.scrumify.scrumify.api.dto.response.sprint.SprintPbiResponse;
import com.scrumify.scrumify.api.dto.response.sprint.SprintResponse;
import com.scrumify.scrumify.api.dto.response.sprint.SprintStatusResponse;
import com.scrumify.scrumify.application.scrum.command.addpbitosprint.AddPbiToSprintCommand;
import com.scrumify.scrumify.application.scrum.command.addpbitosprint.AddPbiToSprintResult;
import com.scrumify.scrumify.application.scrum.command.createsprint.CreateSprintCommand;
import com.scrumify.scrumify.application.scrum.command.createsprint.SprintResult;
import com.scrumify.scrumify.application.scrum.command.updatesprint.UpdateSprintCommand;
import com.scrumify.scrumify.application.scrum.command.updatesprintstatus.SprintStatusAction;
import com.scrumify.scrumify.application.scrum.command.updatesprintstatus.SprintStatusResult;
import com.scrumify.scrumify.application.scrum.command.updatesprintstatus.UpdateSprintStatusCommand;
import com.scrumify.scrumify.application.scrum.query.detailsprint.SprintDetailResult;
import com.scrumify.scrumify.application.scrum.query.listsprint.SprintListResult;

public final class SprintMapper {
    private SprintMapper() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static CreateSprintCommand toCreateSprintCommand(UUID projectId, CreateSprintRequest request) {
        return new CreateSprintCommand(
                projectId,
                request.name(),
                request.goal(),
                request.startDate(),
                request.endDate());
    }

    public static UpdateSprintCommand toUpdateSprintCommand(
            UUID projectId, UUID sprintId, UpdateSprintRequest request) {
        return new UpdateSprintCommand(
                projectId,
                sprintId,
                request.isNamePresent(),
                request.getName(),
                request.isGoalPresent(),
                request.getGoal(),
                request.isStartDatePresent(),
                request.getStartDate(),
                request.isEndDatePresent(),
                request.getEndDate());
    }

    public static AddPbiToSprintCommand toAddPbiToSprintCommand(
            UUID projectId, UUID sprintId, AddPbiToSprintRequest request) {
        return new AddPbiToSprintCommand(projectId, sprintId, request.sprintId(), request.pbis());
    }

    public static UpdateSprintStatusCommand toUpdateSprintStatusCommand(
            UUID projectId, UUID sprintId, UpdateSprintStatusRequest request) {
        return new UpdateSprintStatusCommand(
                projectId,
                sprintId,
                SprintStatusAction.valueOf(request.action()));
    }

    public static SprintResponse toSprintResponse(SprintResult result) {
        return new SprintResponse(
                result.id(),
                result.projectId(),
                result.code(),
                result.name(),
                result.goal(),
                result.status(),
                result.startDate(),
                result.endDate(),
                result.completedAt(),
                toUserSummary(result.createdBy()),
                result.createdAt(),
                result.updatedAt());
    }

    public static SprintListResponse toSprintListResponse(SprintListResult result) {
        List<SprintListResponse.SprintListItem> items = result.items().stream()
                .map(item -> new SprintListResponse.SprintListItem(
                        item.sprint().id(),
                        item.sprint().projectId(),
                        item.sprint().code(),
                        item.sprint().name(),
                        item.sprint().goal(),
                        item.sprint().status(),
                        item.sprint().startDate(),
                        item.sprint().endDate(),
                        item.sprint().completedAt(),
                        toUserSummary(item.sprint().createdBy()),
                        item.sprint().createdAt(),
                        item.sprint().updatedAt(),
                        item.pbisCount(),
                        item.spCount(),
                        item.resolvedSp()))
                .toList();
        var stat = new SprintListResponse.SprintStatistic(
                result.statistic().activeVelocity(),
                result.statistic().pace(),
                result.statistic().completedPbisCount(),
                result.statistic().avgCommitment());
        return new SprintListResponse(items, stat);
    }

    public static SprintDetailResponse toSprintDetailResponse(SprintDetailResult result) {
        return new SprintDetailResponse(toSprintResponse(result.sprint()));
    }

    public static SprintPbiResponse toSprintPbiResponse(AddPbiToSprintResult result) {
        return new SprintPbiResponse(result.sprintId(), result.pbis(), result.addedAt());
    }

    public static SprintStatusResponse toSprintStatusResponse(SprintStatusResult result) {
        List<PbiResponse> donePbis = result.donePbis() == null
                ? null
                : result.donePbis().stream().map(PbiMapper::toPbiResponse).toList();
        List<PbiResponse> unfinishedPbis = result.unfinishedPbis() == null
                ? null
                : result.unfinishedPbis().stream().map(PbiMapper::toPbiResponse).toList();
        SprintResult sprint = result.sprint();
        return new SprintStatusResponse(
                sprint.id(),
                sprint.projectId(),
                sprint.code(),
                sprint.name(),
                sprint.goal(),
                sprint.status(),
                sprint.startDate(),
                sprint.endDate(),
                sprint.completedAt(),
                donePbis,
                unfinishedPbis,
                toUserSummary(sprint.createdBy()),
                sprint.createdAt(),
                sprint.updatedAt());
    }

    private static SprintResponse.UserSummary toUserSummary(SprintResult.UserSummaryResult createdBy) {
        return createdBy == null ? null : new SprintResponse.UserSummary(createdBy.id(), createdBy.name());
    }
}
