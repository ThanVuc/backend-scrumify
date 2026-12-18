package com.scrumify.scrumify.application.statistic.model;

import java.time.LocalDate;
import java.util.UUID;

public record ActiveSprintInfo(
        UUID id,
        String code,
        String name,
        LocalDate startDate,
        LocalDate endDate) {
}
