package com.scrumify.scrumify.api.mapper;

import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.api.dto.request.checklist.CreateChecklistRequest;
import com.scrumify.scrumify.api.dto.request.checklist.UpdateChecklistRequest;
import com.scrumify.scrumify.api.dto.response.checklist.ChecklistListResponse;
import com.scrumify.scrumify.api.dto.response.checklist.ChecklistResponse;
import com.scrumify.scrumify.application.scrum.command.createchecklist.ChecklistResult;
import com.scrumify.scrumify.application.scrum.command.createchecklist.CreateChecklistCommand;
import com.scrumify.scrumify.application.scrum.command.updatechecklist.UpdateChecklistCommand;

public final class ChecklistMapper {
    private ChecklistMapper() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static CreateChecklistCommand toCreateChecklistCommand(UUID taskId, CreateChecklistRequest request) {
        return new CreateChecklistCommand(taskId, request.name());
    }

    public static UpdateChecklistCommand toUpdateChecklistCommand(UUID checklistId, UpdateChecklistRequest request) {
        return new UpdateChecklistCommand(
                checklistId,
                request.isNamePresent(),
                request.getName(),
                request.isDonePresent(),
                request.getIsDone());
    }

    public static ChecklistResponse toChecklistResponse(ChecklistResult result) {
        return new ChecklistResponse(
                result.id(),
                result.taskId(),
                result.name(),
                result.isDone(),
                result.createdAt(),
                result.updatedAt());
    }

    public static ChecklistListResponse toChecklistListResponse(List<ChecklistResult> results) {
        return new ChecklistListResponse(results.stream().map(ChecklistMapper::toChecklistResponse).toList());
    }
}
