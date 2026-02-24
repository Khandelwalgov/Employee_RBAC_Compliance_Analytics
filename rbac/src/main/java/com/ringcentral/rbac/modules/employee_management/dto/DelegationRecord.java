package com.ringcentral.rbac.modules.employee_management.dto;

import java.time.LocalDate;
import java.util.UUID;

public record DelegationRecord(UUID idFrom, UUID idTo, LocalDate startDate, LocalDate endDate) {
}
