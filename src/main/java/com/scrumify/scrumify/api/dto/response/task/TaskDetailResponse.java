package com.scrumify.scrumify.api.dto.response.task;

import java.util.List;

import com.scrumify.scrumify.api.dto.response.checklist.ChecklistResponse;
import com.scrumify.scrumify.api.dto.response.comment.CommentResponse;
import com.scrumify.scrumify.api.dto.response.pbi.TaskResponse;
import com.scrumify.scrumify.api.dto.response.worklog.WorklogResponse;

public record TaskDetailResponse(
        TaskResponse task,
        List<ChecklistResponse> checklists,
        List<WorklogResponse> worklogs,
        List<CommentResponse> comments) {
}
