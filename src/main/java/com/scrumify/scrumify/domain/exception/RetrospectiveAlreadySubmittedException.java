package com.scrumify.scrumify.domain.exception;

public class RetrospectiveAlreadySubmittedException extends ConflictException {
    public RetrospectiveAlreadySubmittedException() {
        super("retrospective.submission.already_submitted", "You have already submitted your reflection for this Sprint");
    }
}
