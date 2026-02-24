package com.ringcentral.rbac.modules.employee_management.repository;

import com.ringcentral.rbac.modules.employee_management.entity.Attendance;
import com.ringcentral.rbac.modules.employee_management.entity.WorkMode;
import com.ringcentral.rbac.modules.employee_management.entity.Employee;
import com.ringcentral.rbac.modules.employee_management.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByEmployee(Employee employee);

    List<Attendance> findByEmployee_LocationAndWorkDateAndWorkMode(Location location, LocalDate localDate, WorkMode workMode);

    Optional<Attendance> findByEmployeeAndWorkDate(Employee emp, LocalDate localDate);

    List<Attendance> findByEmployeeAndWorkModeAndWorkDateBetween(Employee emp, WorkMode workMode, LocalDate startDate, LocalDate endDate);
    List<Attendance> findByEmployeeAndWorkDateBetween(Employee emp, LocalDate startDate, LocalDate endDate);

    @Query(value = "SELECT COALESCE(AVG(duration_minutes), 0) / 60.0 FROM attendance " + "WHERE employee_id = :empId AND work_date BETWEEN :start AND :end", nativeQuery = true)
    Double getAvgHoursInRange(@Param("empId") UUID empId, @Param("start") LocalDate start, @Param("end") LocalDate end);


    @Query(value = "SELECT COALESCE(SUM(duration_minutes), 0) / (60.0 * :weeks) FROM attendance " + "WHERE employee_id = :empId " + "AND DAYOFWEEK(work_date) IN (1, 7) " + "AND work_date >= DATE_SUB(CURDATE(), INTERVAL :weeks WEEK)", nativeQuery = true)
    Double getAvgWeekendHours(@Param("empId") UUID empId, @Param("weeks") int weeks);

    @Query(value = "SELECT COUNT(*) FROM attendance " + "WHERE employee_id = :empId " + "AND duration_minutes >= 600 " + "AND work_date >= DATE_SUB(CURDATE(), INTERVAL 14 DAY)", nativeQuery = true)
    Integer getConsecutiveHighHourDays(@Param("empId") UUID empId);
}

