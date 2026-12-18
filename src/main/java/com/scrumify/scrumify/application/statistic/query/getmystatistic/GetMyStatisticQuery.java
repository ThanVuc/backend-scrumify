package com.scrumify.scrumify.application.statistic.query.getmystatistic;

import java.util.UUID;

import com.scrumify.scrumify.application.statistic.model.StatisticRange;

public record GetMyStatisticQuery(
        UUID projectId,
        StatisticRange range) {
}
