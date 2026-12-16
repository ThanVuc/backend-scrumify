package com.scrumify.scrumify.domain.exception;

public class DailyNewsForbiddenException extends ForbiddenException {
    public DailyNewsForbiddenException() {
        super("daily_news.project.forbidden", "You do not have access to this project");
    }
}
