package com.ringcentral.rbac.common.exception_handling.exceptions;

public class EmployeeDoesNotExistException extends RuntimeException {
    public EmployeeDoesNotExistException(String message) {
        super(message);
    }
}
