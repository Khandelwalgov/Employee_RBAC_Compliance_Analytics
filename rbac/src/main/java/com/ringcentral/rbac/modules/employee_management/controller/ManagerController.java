package com.ringcentral.rbac.modules.employee_management.controller;

import com.ringcentral.rbac.modules.employee_management.service.AttendanceService;
import com.ringcentral.rbac.modules.employee_management.dto.DelegationRecord;
import com.ringcentral.rbac.modules.employee_management.dto.ProfileStatsDto;
import com.ringcentral.rbac.modules.employee_management.entity.Delegation;
import com.ringcentral.rbac.modules.employee_management.service.DelegationService;
import com.ringcentral.rbac.modules.employee_management.service.EmployeeService;
import com.ringcentral.rbac.modules.employee_management.service.HeirarchyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/manager")
public class ManagerController {
    private HeirarchyService heirarchyService;
    private EmployeeService employeeService;
    private AttendanceService attendanceService;
    private DelegationService delegationService;

    public ManagerController(HeirarchyService heirarchyService, EmployeeService employeeService, AttendanceService attendanceService,DelegationService delegationService) {
        this.heirarchyService = heirarchyService;
        this.employeeService = employeeService;
        this.attendanceService = attendanceService;
        this.delegationService = delegationService;
    }

    @GetMapping("/team/stats")
    public ResponseEntity<List<ProfileStatsDto>> hierarchyStatsCheck(UUID id){
        List<ProfileStatsDto> stats= heirarchyService.recursiveStatsCheck(id);
        return ResponseEntity.ok(stats);
    }

    @PostMapping("/delegate")
    public ResponseEntity<Delegation> delegate(@RequestBody DelegationRecord delegationRecord){
        Delegation delegation=delegationService.addNewDelegation(delegationRecord.idFrom(),delegationRecord.idTo(),delegationRecord.startDate(),delegationRecord.endDate());
        return ResponseEntity.status(HttpStatus.CREATED).body(delegation);
    }

}
