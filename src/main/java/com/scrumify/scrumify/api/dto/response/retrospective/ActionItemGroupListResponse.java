package com.scrumify.scrumify.api.dto.response.retrospective;

import java.util.List;
import java.util.UUID;

public record ActionItemGroupListResponse(
        ActionItemCounts counts,
        List<ActionItemGroup> groups) {

    public record ActionItemCounts(
            int all,
            int open,
            int done) {
    }

    public record ActionItemGroup(
            UUID improvementItemId,
            String improvementContent,
            UUID sprintId,
            String sprintName,
            List<ActionItemResponse> actionItems) {
    }
}
