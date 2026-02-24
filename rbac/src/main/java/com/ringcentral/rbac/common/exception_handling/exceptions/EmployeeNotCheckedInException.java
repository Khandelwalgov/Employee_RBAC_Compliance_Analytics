package com.ringcentral.rbac.common.exception_handling.exceptions;

public class EmployeeNotCheckedInException extends RuntimeException {
    public EmployeeNotCheckedInException(String message) {
        super(message);
    }
}
