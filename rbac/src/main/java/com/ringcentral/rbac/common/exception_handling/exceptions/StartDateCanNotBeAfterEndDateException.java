package com.ringcentral.rbac.common.exception_handling.exceptions;

public class StartDateCanNotBeAfterEndDateException extends RuntimeException {
    public StartDateCanNotBeAfterEndDateException(String message) {
        super(message);
    }
}
