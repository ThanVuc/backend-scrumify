package com.scrumify.scrumify.domain.exception;

public class DailyCheckinReasonRequiredException extends BusinessValidationException {
    public DailyCheckinReasonRequiredException() {
        super("daily_checkin.checkin.reason_required",
                "A no-worklog reason is required when assigned tasks have no logged work");
    }
}
