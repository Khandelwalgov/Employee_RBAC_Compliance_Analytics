package com.ringcentral.rbac.modules.employee_management.controller;

import com.ringcentral.rbac.modules.employee_management.service.AttendanceService;
import com.ringcentral.rbac.modules.employee_management.dto.AttendanceRecord;
import com.ringcentral.rbac.modules.employee_management.dto.ProfileStatsDto;
import com.ringcentral.rbac.modules.employee_management.service.CalendarService;
import com.ringcentral.rbac.modules.employee_management.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/me")
public class EmployeeController {
    private EmployeeService employeeService;
    private AttendanceService attendanceService;
    private CalendarService calendarService;

    public EmployeeController(EmployeeService employeeService, AttendanceService attendanceService, CalendarService calendarService) {
        this.employeeService = employeeService;
        this.attendanceService = attendanceService;
        this.calendarService = calendarService;
    }

    @GetMapping("/profile")
    public ResponseEntity<ProfileStatsDto> profileStats(@RequestParam UUID id){
        ProfileStatsDto profileStatsDto = employeeService.statsProfileCreate(id);
        return ResponseEntity.ok(profileStatsDto);
    }

    @PostMapping("/check-in")
    @ResponseStatus(HttpStatus.CREATED)
    public void checkIn(@RequestBody AttendanceRecord attendanceRecord){
        attendanceService.markAttendance(attendanceRecord.id(), attendanceRecord.workMode(), attendanceRecord.username());
    }

    @PatchMapping("/check-out")
    @ResponseStatus(HttpStatus.OK)
    public void checkOut(@RequestBody AttendanceRecord attendanceRecord){
        attendanceService.checkOut(attendanceRecord.id(),attendanceRecord.username());
    }
}
