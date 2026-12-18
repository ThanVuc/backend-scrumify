package com.scrumify.scrumify.domain.exception;

public class StatisticForbiddenException extends ForbiddenException {
    public StatisticForbiddenException() {
        super("statistic.access.forbidden", "You do not have access to this project's statistics");
    }
}
