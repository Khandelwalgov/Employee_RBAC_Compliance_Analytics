package com.ringcentral.rbac.modules.employee_management.controller;

import com.ringcentral.rbac.modules.employee_management.service.AttendanceService;
import com.ringcentral.rbac.modules.auth.dto.OnboardingRequest;
import com.ringcentral.rbac.modules.employee_management.dto.EmployeeDto;
import com.ringcentral.rbac.modules.employee_management.dto.HolidayUploadRequest;
import com.ringcentral.rbac.modules.employee_management.entity.Employee;
import com.ringcentral.rbac.modules.employee_management.entity.Holiday;
import com.ringcentral.rbac.modules.employee_management.service.CalendarService;
import com.ringcentral.rbac.modules.employee_management.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {
    private EmployeeService employeeService;
    private CalendarService calendarService;
    private AttendanceService attendanceService;

    public AdminController(EmployeeService employeeService, CalendarService calendarService, AttendanceService attendanceService) {
        this.employeeService = employeeService;
        this.calendarService = calendarService;
        this.attendanceService = attendanceService;
    }

    @PostMapping("/onboard")
    public ResponseEntity<EmployeeDto> onboard(@RequestBody OnboardingRequest request){
        Employee newEmployee= employeeService.onboardEmployee(request.employee(),request.user());
        return ResponseEntity.status(HttpStatus.CREATED).body(new EmployeeDto(newEmployee));
    }

    @PatchMapping("/employees/{employeeId}")
    public ResponseEntity<EmployeeDto> update(@PathVariable UUID employeeId, @RequestBody EmployeeDto employeeDto){
        Employee emp = employeeService.updateEmployee(employeeId, employeeDto);
        return ResponseEntity.status(HttpStatus.OK).body(new EmployeeDto(emp));
    }

    @PostMapping("/locations/{locationId}/holidays/upload")
    public ResponseEntity<List<Holiday>> uploadHoliday(@PathVariable Integer locationId, @RequestBody HolidayUploadRequest holidayUploadRequest){
        List<Holiday> newHolidays= calendarService.uploadHolidays(locationId, holidayUploadRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(newHolidays);
    }

    @GetMapping("/wfo-employees-today/{locationId}")
    public ResponseEntity<List<EmployeeDto>> safetyCheck(@PathVariable Integer locationId){
        List<EmployeeDto> employees=attendanceService.employeesInWfoModeToday(locationId);
        return ResponseEntity.status(HttpStatus.OK).body(employees);
    }



}
