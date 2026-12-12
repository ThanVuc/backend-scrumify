package com.scrumify.scrumify.domain.exception;

public class RetrospectiveForbiddenException extends ForbiddenException {
    public RetrospectiveForbiddenException() {
        super("retrospective.access.forbidden", "You do not have permission to perform this retrospective action");
    }

    public RetrospectiveForbiddenException(String detail) {
        super("retrospective.access.forbidden", detail);
    }
}
