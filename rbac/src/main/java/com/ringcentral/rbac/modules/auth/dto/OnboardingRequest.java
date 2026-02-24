package com.ringcentral.rbac.modules.auth.dto;

import com.ringcentral.rbac.modules.employee_management.dto.EmployeeDto;
import jakarta.validation.Valid;

public record OnboardingRequest(
        @Valid EmployeeDto employee,
        @Valid UserDto user
) {}
