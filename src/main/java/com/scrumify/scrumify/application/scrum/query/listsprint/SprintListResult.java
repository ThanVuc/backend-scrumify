package com.scrumify.scrumify.application.scrum.query.listsprint;

import java.util.List;

import com.scrumify.scrumify.application.scrum.command.createsprint.SprintResult;

public record SprintListResult(
        List<SprintListItemResult> items,
        SprintStatisticResult statistic) {

    public record SprintListItemResult(
            SprintResult sprint,
            int pbisCount,
            int spCount,
            int resolvedSp) {
    }

    public record SprintStatisticResult(
            int activeVelocity,
            double pace,
            int completedPbisCount,
            double avgCommitment) {
    }
}
