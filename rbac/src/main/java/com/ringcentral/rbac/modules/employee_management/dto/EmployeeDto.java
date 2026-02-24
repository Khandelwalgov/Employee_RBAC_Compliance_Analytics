package com.ringcentral.rbac.modules.employee_management.dto;

import com.ringcentral.rbac.modules.employee_management.entity.Employee;
import lombok.Data;
import java.util.UUID;

@Data
public class EmployeeDto {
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
    private Boolean isActive;

    public EmployeeDto() {
    }

    public EmployeeDto(UUID id, Long userId, String username, Integer locationId, String locationName, UUID managerId, String managerName, String firstName, String lastName, String email, String designation, Boolean isActive) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.locationId = locationId;
        this.locationName = locationName;
        this.managerId = managerId;
        this.managerName = managerName;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.designation = designation;
        this.isActive = isActive;
    }

    public EmployeeDto(Employee employee) {
        this.id = employee.getId();
        this.firstName = employee.getFirstName();
        this.lastName = employee.getLastName();
        this.email = employee.getEmail();
        this.designation = employee.getDesignation();
        this.isActive = employee.getIsActive();

        if (employee.getUser() != null) {
            this.username = employee.getUser().getUsername();
            this.userId=employee.getUser().getId();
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