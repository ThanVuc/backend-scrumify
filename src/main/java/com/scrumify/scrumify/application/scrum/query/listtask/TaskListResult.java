package com.scrumify.scrumify.application.scrum.query.listtask;

import java.util.List;

import com.scrumify.scrumify.application.common.model.PaginationResult;
import com.scrumify.scrumify.application.scrum.query.detailpbi.TaskItemResult;

public record TaskListResult(
        List<TaskItemResult> items,
        PaginationResult pagination) {
}
