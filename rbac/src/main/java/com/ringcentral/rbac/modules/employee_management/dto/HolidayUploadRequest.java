package com.ringcentral.rbac.modules.employee_management.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class HolidayUploadRequest {
    private List<HolidayEntry> holidays;
    @Data
    public static class HolidayEntry {
        private LocalDate date;
        private String description;
    }
}
