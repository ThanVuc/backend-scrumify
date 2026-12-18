package com.scrumify.scrumify.application.statistic.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailyWorklogRow(
        LocalDate logDate,
        BigDecimal loggedHours) {
}
