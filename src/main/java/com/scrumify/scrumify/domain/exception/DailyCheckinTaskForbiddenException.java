package com.scrumify.scrumify.domain.exception;

public class DailyCheckinTaskForbiddenException extends ForbiddenException {
    public DailyCheckinTaskForbiddenException() {
        super("daily_checkin.task.forbidden", "You do not have permission to update this task");
    }
}
