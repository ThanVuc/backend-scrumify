package com.scrumify.scrumify.api.mapper;

import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.api.dto.request.task.CreateTaskRequest;
import com.scrumify.scrumify.api.dto.request.task.UpdateTaskRequest;
import com.scrumify.scrumify.api.dto.response.common.PaginationMeta;
import com.scrumify.scrumify.api.dto.response.pbi.TaskResponse;
import com.scrumify.scrumify.api.dto.response.task.TaskDetailResponse;
import com.scrumify.scrumify.api.dto.response.task.TaskListResponse;
import com.scrumify.scrumify.application.scrum.command.createtask.CreateTaskCommand;
import com.scrumify.scrumify.application.scrum.command.updatetask.UpdateTaskCommand;
import com.scrumify.scrumify.application.scrum.query.detailpbi.TaskItemResult;
import com.scrumify.scrumify.application.scrum.query.detailtask.TaskDetailResult;
import com.scrumify.scrumify.application.scrum.query.listtask.ListTaskQuery;
import com.scrumify.scrumify.application.scrum.query.listtask.TaskListResult;
import com.scrumify.scrumify.application.scrum.query.listtask.TaskSort;
import com.scrumify.scrumify.domain.entity.task.TaskPriority;
import com.scrumify.scrumify.domain.entity.task.TaskStatus;
import com.scrumify.scrumify.domain.entity.task.TaskWorkType;

public final class TaskMapper {
    private TaskMapper() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static CreateTaskCommand toCreateTaskCommand(UUID projectId, CreateTaskRequest request) {
        return new CreateTaskCommand(
                projectId,
                request.title(),
                request.description(),
                request.pbiId(),
                request.isDebt(),
                request.workType() == null ? TaskWorkType.DEVELOPMENT : TaskWorkType.valueOf(request.workType()),
                request.assigneeId(),
                request.startDate(),
                request.dueDate(),
                TaskPriority.valueOf(request.priority()),
                request.estimatedTimeHour());
    }

    public static ListTaskQuery toListTaskQuery(
            UUID projectId,
            UUID pbiId,
            Boolean isDebt,
            String workType,
            String status,
            String priority,
            UUID assigneeId,
            UUID sprintId,
            String search,
            String sort,
            Integer page,
            Integer size,
            Boolean pageIgnore) {
        return new ListTaskQuery(
                projectId,
                pbiId,
                isDebt,
                workType == null ? null : TaskWorkType.valueOf(workType),
                status == null ? null : TaskStatus.valueOf(status),
                priority == null ? null : TaskPriority.valueOf(priority),
                assigneeId,
                sprintId,
                search,
                TaskSort.fromParam(sort, sprintId),
                page == null ? 1 : page,
                size == null ? 20 : size,
                Boolean.TRUE.equals(pageIgnore));
    }

    public static UpdateTaskCommand toUpdateTaskCommand(UUID projectId, UUID taskId, UpdateTaskRequest request) {
        return new UpdateTaskCommand(
                projectId,
                taskId,
                request.isTitlePresent(),
                request.getTitle(),
                request.isDescriptionPresent(),
                request.getDescription(),
                request.isStatusPresent(),
                request.isStatusPresent() && request.getStatus() != null
                        ? TaskStatus.valueOf(request.getStatus())
                        : null,
                request.isPbiIdPresent(),
                request.getPbiId(),
                request.isDebtPresent(),
                request.getIsDebt(),
                request.isWorkTypePresent(),
                request.isWorkTypePresent() && request.getWorkType() != null
                        ? TaskWorkType.valueOf(request.getWorkType())
                        : null,
                request.isAssigneeIdPresent(),
                request.getAssigneeId(),
                request.isStartDatePresent(),
                request.getStartDate(),
                request.isDueDatePresent(),
                request.getDueDate(),
                request.isPriorityPresent(),
                request.isPriorityPresent() && request.getPriority() != null
                        ? TaskPriority.valueOf(request.getPriority())
                        : null,
                request.isEstimatedTimeHourPresent(),
                request.getEstimatedTimeHour(),
                request.isMoveBelowTaskIdPresent(),
                request.getMoveBelowTaskId(),
                request.getArchived());
    }

    public static TaskResponse toTaskResponse(TaskItemResult result) {
        return PbiMapper.toTaskResponse(result);
    }

    public static TaskListResponse toTaskListResponse(TaskListResult result) {
        return new TaskListResponse(
                result.items().stream().map(PbiMapper::toTaskResponse).toList(),
                PaginationMeta.from(result.pagination()));
    }

    public static TaskDetailResponse toTaskDetailResponse(TaskDetailResult result) {
        return new TaskDetailResponse(
                PbiMapper.toTaskResponse(result.task()),
                result.checklists().stream().map(ChecklistMapper::toChecklistResponse).toList(),
                result.worklogs().stream().map(WorklogMapper::toWorklogResponse).toList(),
                result.comments().stream().map(CommentMapper::toCommentResponse).toList());
    }
}
