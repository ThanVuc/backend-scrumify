package com.scrumify.scrumify.api.mapper;

import java.util.UUID;

import com.scrumify.scrumify.api.dto.request.epic.CreateEpicRequest;
import com.scrumify.scrumify.api.dto.request.epic.UpdateEpicRequest;
import com.scrumify.scrumify.api.dto.response.epic.EpicDetailResponse;
import com.scrumify.scrumify.api.dto.response.epic.EpicListResponse;
import com.scrumify.scrumify.api.dto.response.epic.EpicResponse;
import com.scrumify.scrumify.application.scrum.command.createepic.CreateEpicCommand;
import com.scrumify.scrumify.application.scrum.command.createepic.EpicResult;
import com.scrumify.scrumify.application.scrum.command.updateepic.UpdateEpicCommand;
import com.scrumify.scrumify.application.scrum.query.detailepic.EpicDetailResult;
import com.scrumify.scrumify.application.scrum.query.listepic.EpicListResult;

public final class EpicMapper {
    private EpicMapper() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static CreateEpicCommand toCreateEpicCommand(UUID projectId, CreateEpicRequest request) {
        return new CreateEpicCommand(projectId, request.name(), request.description());
    }

    public static UpdateEpicCommand toUpdateEpicCommand(UUID epicId, UpdateEpicRequest request) {
        return new UpdateEpicCommand(
                epicId,
                request.isNamePresent(),
                request.getName(),
                request.isDescriptionPresent(),
                request.getDescription(),
                request.isPbisPresent(),
                request.getPbis(),
                request.getArchived());
    }

    public static EpicResponse toEpicResponse(EpicResult result) {
        return new EpicResponse(
                result.id(),
                result.projectId(),
                result.code(),
                result.name(),
                result.description(),
                toUserSummary(result.createdBy()),
                result.createdAt(),
                result.updatedAt(),
                result.archivedAt());
    }

    public static EpicListResponse toEpicListResponse(EpicListResult result) {
        var items = result.items().stream()
                .map(item -> new EpicListResponse.EpicListItem(
                        item.id(),
                        item.projectId(),
                        item.code(),
                        item.name(),
                        item.description(),
                        new EpicListResponse.EpicItemStatistic(
                                item.statistic().completionCount(),
                                item.statistic().inProgressCount(),
                                item.statistic().completionPercentage()),
                        toUserSummary(item.createdBy()),
                        item.createdAt(),
                        item.updatedAt(),
                        item.archivedAt()))
                .toList();
        var statistic = new EpicListResponse.EpicStatistic(
                result.statistic().totalEpics(),
                result.statistic().totalPBIs(),
                result.statistic().overallCompletion());
        return new EpicListResponse(items, statistic);
    }

    public static EpicDetailResponse toEpicDetailResponse(EpicDetailResult result) {
        var backlogItems = result.backlogItems().stream()
                .map(item -> new EpicDetailResponse.EpicBacklogItem(
                        item.id(),
                        item.title(),
                        item.status(),
                        item.code(),
                        item.storyPoint()))
                .toList();
        return new EpicDetailResponse(
                result.id(),
                result.projectId(),
                result.code(),
                result.name(),
                result.description(),
                backlogItems,
                toUserSummary(result.createdBy()),
                result.createdAt(),
                result.updatedAt(),
                result.archivedAt());
    }

    private static EpicResponse.UserSummary toUserSummary(EpicResult.UserSummaryResult createdBy) {
        return createdBy == null
                ? null
                : new EpicResponse.UserSummary(createdBy.id(), createdBy.name());
    }
}
