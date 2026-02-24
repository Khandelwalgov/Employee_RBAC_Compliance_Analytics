package com.ringcentral.rbac.common.exception_handling.exceptions;

public class DelegationNotAllowedException extends RuntimeException {
    public DelegationNotAllowedException(String message) {
        super(message);
    }
}
