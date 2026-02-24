package com.ringcentral.rbac.modules.employee_management.repository;

import com.ringcentral.rbac.modules.employee_management.entity.Holiday;
import com.ringcentral.rbac.modules.employee_management.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface HolidayRepository extends JpaRepository<Holiday, Long> {
    List<Holiday> findAllByLocation(Location location);
    List<Holiday> findAllByLocationAndHolidayDateBetween(Location location, LocalDate startDate, LocalDate endDate);

}
