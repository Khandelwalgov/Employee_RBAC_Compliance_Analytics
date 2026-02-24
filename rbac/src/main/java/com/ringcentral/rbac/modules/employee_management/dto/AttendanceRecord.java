package com.ringcentral.rbac.modules.employee_management.dto;

import com.ringcentral.rbac.modules.employee_management.entity.WorkMode;

import java.util.UUID;

public record AttendanceRecord(UUID id, String username, WorkMode workMode) {}
