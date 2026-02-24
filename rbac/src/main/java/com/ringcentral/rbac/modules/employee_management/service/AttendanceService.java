package com.ringcentral.rbac.modules.employee_management.service;


import com.ringcentral.rbac.common.exception_handling.exceptions.EmployeeAlreadyCheckedInException;
import com.ringcentral.rbac.common.exception_handling.exceptions.EmployeeDoesNotExistException;
import com.ringcentral.rbac.common.exception_handling.exceptions.EmployeeNotCheckedInException;
import com.ringcentral.rbac.modules.analytics.entity.BurnoutRequest;
import com.ringcentral.rbac.modules.employee_management.entity.Attendance;
import com.ringcentral.rbac.modules.employee_management.entity.WorkMode;
import com.ringcentral.rbac.modules.employee_management.repository.AttendanceRepository;
import com.ringcentral.rbac.modules.employee_management.dto.EmployeeDto;
import com.ringcentral.rbac.modules.employee_management.entity.Employee;
import com.ringcentral.rbac.modules.employee_management.entity.Location;
import com.ringcentral.rbac.modules.employee_management.repository.EmployeeRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AttendanceService {
    private AttendanceRepository attendanceRepository;
    private EmployeeRepository employeeRepository;
    private LocationService locationService;

    public AttendanceService(AttendanceRepository theAttendanceRepository, EmployeeRepository theEmployeeRepository, LocationService theLocationService){
        attendanceRepository=theAttendanceRepository;
        employeeRepository=theEmployeeRepository;
        locationService=theLocationService;

    }

    @PreAuthorize("#username == authentication.name")
    @Transactional
    public void markAttendance(UUID id, WorkMode workMode, String username){
        Optional<Employee> empOpt =employeeRepository.findById(id);
        if(empOpt.isEmpty()){
            throw new EmployeeDoesNotExistException("Employee does not exist with id: "+ id);
        }
        Employee emp=empOpt.get();
        ZoneId zone = ZoneId.of(emp.getLocation().getTimezoneId());
        ZonedDateTime nowInLocation = ZonedDateTime.now(zone);
        if(attendanceRepository.findByEmployeeAndWorkDate(emp,nowInLocation.toLocalDate()).isEmpty()) {
            Attendance attendance = new Attendance();
            attendance.setEmployee(emp);
            attendance.setWorkMode(workMode);
            attendance.setWorkDate(nowInLocation.toLocalDate());
            attendance.setCheckIn(Instant.now());
            attendanceRepository.save(attendance);
        }
        else{
            throw new EmployeeAlreadyCheckedInException("Employee already Checked in today");
        }
    }

    @PreAuthorize("#username == authentication.name")
    @Transactional
    public void checkOut(UUID id, String username){
        Optional<Employee> empOpt =employeeRepository.findById(id);
        if(empOpt.isEmpty()){
            throw new EmployeeDoesNotExistException("Employee does not exist with id: "+ id);
        }
        Employee emp=empOpt.get();
        ZoneId zone = ZoneId.of(emp.getLocation().getTimezoneId());
        ZonedDateTime nowInLocation = ZonedDateTime.now(zone);
        Optional<Attendance> attendance=attendanceRepository.findByEmployeeAndWorkDate(emp,nowInLocation.toLocalDate());
        if(attendance.isPresent()){
            Attendance attendance1=attendance.get();
            attendance1.setCheckOut(Instant.now());
            long minutes = Duration.between(attendance1.getCheckIn(), attendance1.getCheckOut()).toMinutes();
            attendance1.setDurationMinutes((int) minutes);
            attendanceRepository.save(attendance1);
        }
        else{
            throw new EmployeeNotCheckedInException("Employee did not check in today");
        }
    }

    public Integer employeeNumberOfDaysInWorkModeBetweenDates(Employee emp, LocalDate startDate, LocalDate endDate, WorkMode workMode){
        List<Attendance> attendanceList= attendanceRepository.findByEmployeeAndWorkModeAndWorkDateBetween(emp, workMode,startDate,endDate);
        return attendanceList.size();
    }

    @PreAuthorize("hasRole('ROLE_HR')")
    public List<EmployeeDto> employeesInWfoModeToday(Integer locationId){
        Location location= locationService.findByLocationId(locationId);
        ZoneId zone = ZoneId.of(location.getTimezoneId());
        ZonedDateTime nowInLocation = ZonedDateTime.now(zone);

        List<Attendance> attendances=attendanceRepository.findByEmployee_LocationAndWorkDateAndWorkMode(location,nowInLocation.toLocalDate(),WorkMode.WFO );

        return attendances.stream()
                .map(attendance -> attendance.getEmployee())
                .map(employee -> new EmployeeDto(employee))
                .collect(Collectors.toList());

    }

    public Integer averageTotalDurationBetweenWorkDates(Employee emp, LocalDate startDate, LocalDate endDate){
        List<Integer> duration=attendanceRepository.findByEmployeeAndWorkDateBetween(emp,startDate,endDate).stream().map(Attendance::getDurationMinutes).toList();
        return (int) duration.stream().mapToInt(Integer::intValue).average().orElse(0.0);
    }

    @Transactional
    public BurnoutRequest getBurnoutMetrics(UUID empId) {
        LocalDate today = LocalDate.now();

        Double avg7d = attendanceRepository.getAvgHoursInRange(empId, today.minusDays(7), today);
        Double avg15d = attendanceRepository.getAvgHoursInRange(empId, today.minusDays(15), today);
        Double avg30d = attendanceRepository.getAvgHoursInRange(empId, today.minusDays(30), today);
        Double avg6m = attendanceRepository.getAvgHoursInRange(empId, today.minusMonths(6), today);

        Double wkCurr = attendanceRepository.getAvgWeekendHours(empId, 1);
        Double wk2w = attendanceRepository.getAvgWeekendHours(empId, 2);
        Double wk5w = attendanceRepository.getAvgWeekendHours(empId, 5);
        Double wk27w = attendanceRepository.getAvgWeekendHours(empId, 27);

        Integer consecutive10h = attendanceRepository.getConsecutiveHighHourDays(empId);

        return new BurnoutRequest(
                nullSafe(avg7d), nullSafe(avg15d), nullSafe(avg30d), nullSafe(avg6m),
                nullSafe(wkCurr), nullSafe(wk2w), nullSafe(wk5w), nullSafe(wk27w),
                consecutive10h != null ? consecutive10h : 0
        );
    }

    private double nullSafe(Double value) {
        return value != null ? value : 0.0;
    }
}

