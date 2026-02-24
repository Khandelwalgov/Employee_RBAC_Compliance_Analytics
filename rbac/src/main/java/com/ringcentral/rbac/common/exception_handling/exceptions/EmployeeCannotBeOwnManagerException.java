package com.ringcentral.rbac.common.exception_handling.exceptions;

public class EmployeeCannotBeOwnManagerException extends RuntimeException {
    public EmployeeCannotBeOwnManagerException(String message) {
        super(message);
    }
}
