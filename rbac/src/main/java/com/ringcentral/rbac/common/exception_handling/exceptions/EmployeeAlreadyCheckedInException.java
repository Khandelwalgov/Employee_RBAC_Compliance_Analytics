package com.ringcentral.rbac.common.exception_handling.exceptions;

public class EmployeeAlreadyCheckedInException extends RuntimeException {
    public EmployeeAlreadyCheckedInException(String message) {
        super(message);
    }
}
