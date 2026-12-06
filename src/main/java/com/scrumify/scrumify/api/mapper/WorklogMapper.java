package com.scrumify.scrumify.api.mapper;

import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.api.dto.request.worklog.CreateWorklogRequest;
import com.scrumify.scrumify.api.dto.request.worklog.UpdateWorklogRequest;
import com.scrumify.scrumify.api.dto.response.worklog.WorklogListResponse;
import com.scrumify.scrumify.api.dto.response.worklog.WorklogResponse;
import com.scrumify.scrumify.application.scrum.command.createworklog.CreateWorklogCommand;
import com.scrumify.scrumify.application.scrum.command.createworklog.WorklogResult;
import com.scrumify.scrumify.application.scrum.command.updateworklog.UpdateWorklogCommand;

public final class WorklogMapper {
    private WorklogMapper() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static CreateWorklogCommand toCreateWorklogCommand(UUID taskId, CreateWorklogRequest request) {
        return new CreateWorklogCommand(
                taskId, request.assigneeId(), request.timeHours(), request.logDate(), request.description());
    }

    public static UpdateWorklogCommand toUpdateWorklogCommand(UUID worklogId, UpdateWorklogRequest request) {
        return new UpdateWorklogCommand(
                worklogId,
                request.isAssigneeIdPresent(),
                request.getAssigneeId(),
                request.isTimeHoursPresent(),
                request.getTimeHours(),
                request.isLogDatePresent(),
                request.getLogDate(),
                request.isDescriptionPresent(),
                request.getDescription());
    }

    public static WorklogResponse toWorklogResponse(WorklogResult result) {
        return new WorklogResponse(
                result.id(),
                result.taskId(),
                result.assigneeId(),
                result.timeHours(),
                result.logDate(),
                result.description(),
                result.createdAt(),
                result.updatedAt());
    }

    public static WorklogListResponse toWorklogListResponse(List<WorklogResult> results) {
        return new WorklogListResponse(results.stream().map(WorklogMapper::toWorklogResponse).toList());
    }
}
