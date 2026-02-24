package com.ringcentral.rbac.modules.employee_management.dto;

import com.ringcentral.rbac.modules.employee_management.entity.Employee;
import lombok.Data;

import java.util.UUID;

@Data
public class ProfileStatsDto {
    private UUID id;
    private Long userId;
    private String username;
    private Integer locationId;
    private String locationName;
    private UUID managerId;
    private String managerName;
    private String firstName;
    private String lastName;
    private String email;
    private String designation;

    private Integer wfoDaysRemainingQuarter;
    private Integer wfoDaysCompletedQuarter;
    private Integer workingDaysRemainingQuarter;
    private Double burnoutRiskScore;
    private String burnoutRecommendation;

    private Integer averageWorkingDurationLastSevenDays;
    public ProfileStatsDto(Employee employee) {
        this.id = employee.getId();
        this.firstName = employee.getFirstName();
        this.lastName = employee.getLastName();
        this.email = employee.getEmail();
        this.designation = employee.getDesignation();

        if (employee.getUser() != null) {
            this.userId = employee.getUser().getId();
            this.username = employee.getUser().getUsername();
        }

        if (employee.getLocation() != null) {
            this.locationId = employee.getLocation().getId();
            this.locationName = employee.getLocation().getName();
        }

        if (employee.getManager() != null) {
            this.managerId = employee.getManager().getId();
            this.managerName = employee.getManager().getFirstName() + " " + employee.getManager().getLastName();
        }

    }
}
