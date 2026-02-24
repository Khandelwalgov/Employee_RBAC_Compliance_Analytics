package com.ringcentral.rbac.modules.employee_management.service;

import com.ringcentral.rbac.common.exception_handling.exceptions.DelegationNotAllowedException;
import com.ringcentral.rbac.common.exception_handling.exceptions.EmployeeCannotBeOwnManagerException;
import com.ringcentral.rbac.common.exception_handling.exceptions.EmployeeDoesNotExistException;
import com.ringcentral.rbac.common.exception_handling.exceptions.LocatonDoesNotExistException;
import com.ringcentral.rbac.modules.analytics.entity.BurnoutRequest;
import com.ringcentral.rbac.modules.analytics.service.AnalyticsService;
import com.ringcentral.rbac.modules.employee_management.entity.WorkMode;
import com.ringcentral.rbac.modules.auth.dto.UserDto;
import com.ringcentral.rbac.modules.auth.entity.Users;
import com.ringcentral.rbac.modules.auth.service.UserService;
import com.ringcentral.rbac.modules.employee_management.dto.EmployeeDto;
import com.ringcentral.rbac.modules.employee_management.dto.ProfileStatsDto;
import com.ringcentral.rbac.modules.employee_management.entity.Employee;
import com.ringcentral.rbac.modules.employee_management.entity.Location;
import com.ringcentral.rbac.modules.employee_management.repository.EmployeeRepository;
import com.ringcentral.rbac.modules.employee_management.repository.LocationRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class EmployeeService {
    private EmployeeRepository employeeRepository;
    private UserService userService;
    private LocationRepository locationRepository;
    private CalendarService calendarService;
    private AttendanceService attendanceService;
    private AnalyticsService analyticsService;

    @Autowired
    public EmployeeService(EmployeeRepository theEmployeeRepository, UserService theUserService, LocationRepository theLocationRepository, CalendarService theCalendarService, AttendanceService theAttendanceService, AnalyticsService theAnalyticsService){
        employeeRepository=theEmployeeRepository;
        userService=theUserService;
        locationRepository=theLocationRepository;
        calendarService=theCalendarService;
        attendanceService=theAttendanceService;
        analyticsService=theAnalyticsService;
    }

    @PreAuthorize("hasRole('ROLE_HR')")
    @Transactional
    public Employee onboardEmployee(EmployeeDto employeeDto, UserDto userDto) {
        Users user=userService.saveUser(userDto);
        Employee emp = new Employee();
        emp.setDesignation(employeeDto.getDesignation());
        emp.setEmail(employeeDto.getEmail());
        if (employeeDto.getManagerId() != null && employeeRepository.findById(employeeDto.getManagerId()).isPresent()) {
            emp.setManager(employeeRepository.findById(employeeDto.getManagerId()).get());
        }
        emp.setFirstName(employeeDto.getFirstName());
        emp.setLastName(employeeDto.getLastName());
        emp.setIsActive(employeeDto.getIsActive() != null ? employeeDto.getIsActive() : true);
        emp.setUser(user);
        if(locationRepository.findById(employeeDto.getLocationId()).isEmpty()){
            throw new LocatonDoesNotExistException("Location does not exist: "+ employeeDto.getLocationId());
        }
        emp.setLocation(locationRepository.findById(employeeDto.getLocationId()).get());
        return employeeRepository.save(emp);
    }

    public int dataIntializerNeeded() {
        return 0;
    } //For activating Data Initializer dont change

    @PreAuthorize("hasRole('ROLE_HR')")
    @Transactional
    public Employee updateEmployee(UUID id, EmployeeDto employeeDto) {
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeDoesNotExistException("Employee not found with id: " + id));

        if (employeeDto.getFirstName() != null) {
            existingEmployee.setFirstName(employeeDto.getFirstName());
        }
        if (employeeDto.getLastName() != null) {
            existingEmployee.setLastName(employeeDto.getLastName());
        }
        if (employeeDto.getEmail() != null) {
            existingEmployee.setEmail(employeeDto.getEmail());
        }
        if (employeeDto.getDesignation() != null) {
            existingEmployee.setDesignation(employeeDto.getDesignation());
        }
        if (employeeDto.getIsActive() != null) {
            existingEmployee.setIsActive(employeeDto.getIsActive());
        }

        if (employeeDto.getLocationId() != null) {
            Location newLocation = locationRepository.findById(employeeDto.getLocationId())
                    .orElseThrow(() -> new LocatonDoesNotExistException("Location does not exist, id: "+employeeDto.getLocationId()));
            existingEmployee.setLocation(newLocation);
        }

        if (employeeDto.getManagerId() != null) {
            if (id.equals(employeeDto.getManagerId())) {
                throw new EmployeeCannotBeOwnManagerException("An employee_management cannot be their own manager, id: "+employeeDto.getManagerId());
            }
            Employee newManager = employeeRepository.findById(employeeDto.getManagerId())
                    .orElseThrow(() -> new EmployeeDoesNotExistException("Manager not found with id: "+employeeDto.getManagerId()));
            existingEmployee.setManager(newManager);
        }

        return employeeRepository.save(existingEmployee);
    }

    public Employee getUserById(UUID id ){
        Optional<Employee> emp =employeeRepository.findById(id);

        if(emp.isPresent()){
            return emp.get();
        }

        throw new EmployeeDoesNotExistException("Employee does not exist, id: "+id);
    }

    @PreAuthorize("hasAnyRole('ROLE_AUDITOR','ROLE_EMPLOYEE','ROLE_MANAGER')")
    public ProfileStatsDto statsProfileCreate(UUID id){
        Optional<Employee>emp=employeeRepository.findById(id);
        if(emp.isEmpty()){
            throw new EmployeeDoesNotExistException("Employee does not exist with id: "+ id);
        }
        boolean isHr = SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_HR"));

        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();

        if (!isHr && !emp.get().getUser().getUsername().equals(currentUser)) {
            throw new DelegationNotAllowedException("You can only delegate your own authority, user you tried delegating for: "+emp.get().getId());
        }

            ZoneId zone = ZoneId.of(emp.get().getLocation().getTimezoneId());
            ZonedDateTime nowInLocation = ZonedDateTime.now(zone);
            int month=nowInLocation.getMonthValue();
            int year= nowInLocation.getYear();
            int quarter=(month-1)/3 +1;

            LocalDate startDate=LocalDate.of(year,(quarter-1)*3+1,1);
            LocalDate endDate=startDate.plusMonths(3).minusDays(1);
            int wfoDays =attendanceService.employeeNumberOfDaysInWorkModeBetweenDates(emp.get(),startDate, endDate, WorkMode.WFO);
            int remainingWorkingDays=calendarService.remainingWorkDaysBetweenDays(emp.get().getLocation(), nowInLocation.toLocalDate().plusDays(1), endDate);
            int wfoDaysRemaining= 33-wfoDays;

            if(wfoDaysRemaining<=0){
                wfoDaysRemaining=0;
            }

            ProfileStatsDto profileStatsDto=new ProfileStatsDto(emp.get());
            profileStatsDto.setAverageWorkingDurationLastSevenDays(attendanceService.averageTotalDurationBetweenWorkDates(emp.get(), nowInLocation.toLocalDate().minusDays(7),nowInLocation.toLocalDate()));
            profileStatsDto.setWfoDaysCompletedQuarter(wfoDays);
            profileStatsDto.setWorkingDaysRemainingQuarter(remainingWorkingDays);
            profileStatsDto.setWfoDaysRemainingQuarter(wfoDaysRemaining);

            try {
                BurnoutRequest burnoutData = attendanceService.getBurnoutMetrics(emp.get().getId());
                Map<String, Object> aiResult = analyticsService.getBurnoutRisk(burnoutData);

                profileStatsDto.setBurnoutRiskScore((Double) aiResult.get("risk_score"));
                profileStatsDto.setBurnoutRecommendation((String) aiResult.get("recommendation"));
            } catch (Exception e) {
                profileStatsDto.setBurnoutRiskScore(0.0);
                profileStatsDto.setBurnoutRecommendation("Analytics Unavailable");
            }

            return profileStatsDto;
        }


    @PreAuthorize("hasAnyRole('ROLE_AUDITOR','ROLE_EMPLOYEE','ROLE_MANAGER')")
    public ProfileStatsDto statsProfileCreateUsingEmp(Employee emp){
            ZoneId zone = ZoneId.of(emp.getLocation().getTimezoneId());
            ZonedDateTime nowInLocation = ZonedDateTime.now(zone);
            int month=nowInLocation.getMonthValue();
            int year= nowInLocation.getYear();
            int quarter=(month-1)/3 +1;
            LocalDate startDate=LocalDate.of(year,(quarter-1)*3+1,1);
            LocalDate endDate=startDate.plusMonths(3).minusDays(1);
            int wfoDays =attendanceService.employeeNumberOfDaysInWorkModeBetweenDates(emp,startDate, endDate, WorkMode.WFO);
            int remainingWorkingDays=calendarService.remainingWorkDaysBetweenDays(emp.getLocation(), nowInLocation.toLocalDate().plusDays(1), endDate);
            int wfoDaysRemaining= 33-wfoDays;
            if(wfoDaysRemaining<=0){
                wfoDaysRemaining=0;
            }
            ProfileStatsDto profileStatsDto=new ProfileStatsDto(emp);
            profileStatsDto.setAverageWorkingDurationLastSevenDays(attendanceService.averageTotalDurationBetweenWorkDates(emp, nowInLocation.toLocalDate().minusDays(7),nowInLocation.toLocalDate()));
            profileStatsDto.setWfoDaysCompletedQuarter(wfoDays);
            profileStatsDto.setWorkingDaysRemainingQuarter(remainingWorkingDays);
            profileStatsDto.setWfoDaysRemainingQuarter(wfoDaysRemaining);
            try {
                BurnoutRequest burnoutData = attendanceService.getBurnoutMetrics(emp.getId());
                Map<String, Object> aiResult = analyticsService.getBurnoutRisk(burnoutData);

                profileStatsDto.setBurnoutRiskScore((Double) aiResult.get("risk_score"));
                profileStatsDto.setBurnoutRecommendation((String) aiResult.get("recommendation"));
            } catch (Exception e) {
                profileStatsDto.setBurnoutRiskScore(0.0);
                profileStatsDto.setBurnoutRecommendation("Analytics Unavailable");
            }
            return profileStatsDto;
    }

    @PreAuthorize("hasAnyRole('ROLE_HR','ROLE_MANAGER','ROLE_AUDITOR')")
    public List<Employee> findAllReportees(UUID id){
        return employeeRepository.findAllReportsRecursive(id);
    }

    public Optional<Employee> findByUser_Username(String username){
        return employeeRepository.findByUser_Username(username);
    }
}
