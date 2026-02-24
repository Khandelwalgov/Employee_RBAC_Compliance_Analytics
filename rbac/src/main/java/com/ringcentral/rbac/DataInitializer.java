package com.ringcentral.rbac;

import com.ringcentral.rbac.modules.auth.dto.UserDto;
import com.ringcentral.rbac.modules.auth.entity.Roles;
import com.ringcentral.rbac.modules.auth.repository.RoleRepository;
import com.ringcentral.rbac.modules.employee_management.dto.EmployeeDto;
import com.ringcentral.rbac.modules.employee_management.entity.Employee;
import com.ringcentral.rbac.modules.employee_management.entity.Location;
import com.ringcentral.rbac.modules.employee_management.repository.LocationRepository;
import com.ringcentral.rbac.modules.employee_management.service.EmployeeService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(
            RoleRepository roleRepository,
            LocationRepository locationRepository,
            EmployeeService employeeService) {
        return args -> {
            System.out.println("--- Starting Database Initialization ---");
            if (roleRepository.count() == 0) {
                Roles hr = new Roles();
                hr.setName("ROLE_HR");
                Roles manager = new Roles();
                manager.setName("ROLE_MANAGER");
                Roles employee = new Roles();
                employee.setName("ROLE_EMPLOYEE");
                Roles auditor = new Roles();
                auditor.setName("ROLE_AUDITOR");
                roleRepository.saveAll(List.of(hr, manager, employee, auditor));
                System.out.println("Roles initialized successfully!");
            }
            if (locationRepository.count() == 0) {
                Location loc = new Location();
                loc.setName("Manila HQ");
                loc.setTimezoneId("Asia/Manila");
                loc.setIsRemoteAllowed(true);
                locationRepository.save(loc);
                System.out.println("Location 'Manila HQ' created.");
            }
            Integer defaultLocId = locationRepository.findAll().getFirst().getId();

            if (employeeService.dataIntializerNeeded() != 0) {
                UserDto hrUser = new UserDto();
                hrUser.setUsername("hr_grace");
                hrUser.setPassword("password123");
                hrUser.setRoles(Set.of("ROLE_HR"));
                hrUser.setIsEnabled(true);
                EmployeeDto hrEmp = new EmployeeDto();
                hrEmp.setFirstName("Grace");
                hrEmp.setLastName("HR Head");
                hrEmp.setEmail("grace@ringcentral.com");
                hrEmp.setDesignation("HR Head");
                hrEmp.setIsActive(true);
                hrEmp.setLocationId(defaultLocId);
                Employee savedHr = employeeService.onboardEmployee(hrEmp, hrUser);
                System.out.println("Manager grace onboarded with ID: " + savedHr.getId());
                UserDto managerUser = new UserDto();
                managerUser.setUsername("manager_bob");
                managerUser.setPassword("password123");
                managerUser.setRoles(Set.of("ROLE_MANAGER"));
                managerUser.setIsEnabled(true);
                EmployeeDto managerEmp = new EmployeeDto();
                managerEmp.setFirstName("Bob");
                managerEmp.setLastName("Manager");
                managerEmp.setEmail("bob@ringcentral.com");
                managerEmp.setDesignation("HR Manager");
                managerEmp.setIsActive(true);
                managerEmp.setLocationId(defaultLocId);
                Employee savedManager = employeeService.onboardEmployee(managerEmp, managerUser);
                System.out.println("Manager Bob onboarded with ID: " + savedManager.getId());
                UserDto empUser = new UserDto();
                empUser.setUsername("emp_alice");
                empUser.setPassword("password123");
                empUser.setRoles(Set.of("ROLE_EMPLOYEE"));
                empUser.setIsEnabled(true);
                EmployeeDto empProfile = new EmployeeDto();
                empProfile.setFirstName("Alice");
                empProfile.setLastName("Worker");
                empProfile.setEmail("alice@ringcentral.com");
                empProfile.setDesignation("Developer");
                empProfile.setIsActive(true);
                empProfile.setLocationId(defaultLocId);
                empProfile.setManagerId(savedManager.getId());
                employeeService.onboardEmployee(empProfile, empUser);
                System.out.println("Employee Alice onboarded reporting to Bob.");
            }
            System.out.println("--- Data Initialization Complete ---");
        };
    }
}