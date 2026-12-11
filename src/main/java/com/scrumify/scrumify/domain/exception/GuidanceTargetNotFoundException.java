package com.scrumify.scrumify.domain.exception;

public class GuidanceTargetNotFoundException extends ResourceNotFoundException {
    public GuidanceTargetNotFoundException() {
        super("guidance.target.not_found", "Guidance target not found");
    }
}
