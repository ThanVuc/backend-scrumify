package com.scrumify.scrumify.application.dailycheckin.query.gettodaydailycheckin;

import java.util.UUID;

public record GetTodayDailyCheckinQuery(
        UUID projectId,
        UUID sprintId) {
}
