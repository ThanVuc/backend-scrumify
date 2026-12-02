package com.scrumify.scrumify.domain.exception;

public class ForbiddenException extends BaseException {

    protected ForbiddenException(String code, String detail) {
        super(code, detail);
    }
}
