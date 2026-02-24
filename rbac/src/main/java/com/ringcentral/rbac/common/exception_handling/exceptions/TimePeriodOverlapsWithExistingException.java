package com.ringcentral.rbac.common.exception_handling.exceptions;

public class TimePeriodOverlapsWithExistingException extends RuntimeException {
    public TimePeriodOverlapsWithExistingException(String message) {
        super(message);
    }
}
