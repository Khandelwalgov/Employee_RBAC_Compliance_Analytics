package com.ringcentral.rbac.common.exception_handling.dto;



import java.time.LocalDateTime;

public record ErrorResponse(
        int status,
        String message,
        LocalDateTime timestamp,
        String path
) {}
