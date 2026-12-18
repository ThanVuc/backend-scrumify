package com.scrumify.scrumify.application.statistic.query.gethistorysprintstatistic;

import java.util.UUID;

public record GetHistorySprintStatisticQuery(
        UUID projectId,
        UUID sprintId) {
}
