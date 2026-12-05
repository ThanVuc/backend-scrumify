package com.scrumify.scrumify.api.dto.response.task;

import java.util.List;

import com.scrumify.scrumify.api.dto.response.common.PaginationMeta;
import com.scrumify.scrumify.api.dto.response.pbi.TaskResponse;

public record TaskListResponse(
        List<TaskResponse> items,
        PaginationMeta pagination) {
}
