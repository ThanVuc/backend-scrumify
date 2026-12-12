package com.scrumify.scrumify.application.retrospective.query.listactionitems;

import java.util.List;
import java.util.UUID;

import com.scrumify.scrumify.application.retrospective.model.ActionItemResult;

public record ActionItemGroupListResult(
        ActionItemCountsResult counts,
        List<ActionItemGroupResult> groups) {

    public record ActionItemCountsResult(
            int all,
            int open,
            int done) {
    }

    public record ActionItemGroupResult(
            UUID improvementItemId,
            String improvementContent,
            UUID sprintId,
            String sprintName,
            List<ActionItemResult> actionItems) {
    }
}
