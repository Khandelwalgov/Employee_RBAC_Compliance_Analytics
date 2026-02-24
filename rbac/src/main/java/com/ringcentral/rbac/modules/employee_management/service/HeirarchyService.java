package com.ringcentral.rbac.modules.employee_management.service;


import com.ringcentral.rbac.modules.employee_management.repository.DelegationRepository;
import com.ringcentral.rbac.modules.employee_management.dto.ProfileStatsDto;
import com.ringcentral.rbac.modules.employee_management.entity.Employee;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class HeirarchyService {

    private DelegationRepository delegationRepository;
    private EmployeeService employeeService;
    private AttendanceService attendanceService;

    public HeirarchyService(EmployeeService employeeService, AttendanceService attendanceService, DelegationRepository delegationRepository) {
        this.employeeService = employeeService;
        this.attendanceService = attendanceService;
        this.delegationRepository = delegationRepository;
    }

    @PreAuthorize("hasAnyRole('ROLE_HR', 'ROLE_AUDITOR') " + "or @hierarchyService.isOwnerOrDelegate(#id, authentication.name)")    @Transactional(readOnly = true)
    public List<ProfileStatsDto> recursiveStatsCheck(UUID id){
        Employee manager = employeeService.getUserById(id);
        ZoneId zone = ZoneId.of(manager.getLocation().getTimezoneId());
        ZonedDateTime nowInLocation = ZonedDateTime.now(zone);
        Optional<List<Employee>> delegatedManagers= delegationRepository.findActiveDelegationsTo(id,nowInLocation.toLocalDate());
        List<Employee> allReportees = new ArrayList<>(employeeService.findAllReportees(id));
        if(delegatedManagers.isPresent()){
            for(Employee e:delegatedManagers.get()) {
                allReportees.addAll(employeeService.findAllReportees(e.getId()));
            }
        }
        List<ProfileStatsDto> profiles= Stream.concat(Stream.of(manager), allReportees.stream()).distinct()
                .map(employeeService::statsProfileCreateUsingEmp)
                .toList();
        return profiles;
    }

    public boolean isOwnerOrDelegate(UUID targetEmployeeId, String authenticatedUsername) {

        Employee requester = employeeService.findByUser_Username(authenticatedUsername)
                .orElse(null);

        if (requester == null) return false;

        if (requester.getId().equals(targetEmployeeId)) return true;

        return delegationRepository.findActiveDelegationsTo(requester.getId(), LocalDate.now())
                .map(list -> list.stream().anyMatch(m -> m.getId().equals(targetEmployeeId)))
                .orElse(false);
    }
}
