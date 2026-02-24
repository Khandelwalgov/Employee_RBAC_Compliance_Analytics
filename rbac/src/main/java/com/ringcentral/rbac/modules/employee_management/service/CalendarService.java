package com.ringcentral.rbac.modules.employee_management.service;

import com.ringcentral.rbac.common.exception_handling.exceptions.LocatonDoesNotExistException;
import com.ringcentral.rbac.modules.employee_management.dto.HolidayUploadRequest;
import com.ringcentral.rbac.modules.employee_management.entity.Holiday;
import com.ringcentral.rbac.modules.employee_management.entity.Location;
import com.ringcentral.rbac.modules.employee_management.repository.HolidayRepository;
import com.ringcentral.rbac.modules.employee_management.repository.LocationRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CalendarService {
    private HolidayRepository holidayRepository;
    private LocationRepository locationRepository;

    @Autowired
    public CalendarService(HolidayRepository theHolidayRepository, LocationRepository theLocationRepository){
        holidayRepository=theHolidayRepository;
        locationRepository=theLocationRepository;
    }

    @PreAuthorize("hasRole('ROLE_HR')")
    @Transactional
    public List<Holiday> uploadHolidays(Integer id, HolidayUploadRequest request) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new LocatonDoesNotExistException("Location not found: " + id));

        List<Holiday> holidayEntities = request.getHolidays().stream()
                .map(entry -> {
                    Holiday h = new Holiday();
                    h.setLocation(location);
                    h.setHolidayDate(entry.getDate());
                    h.setDescription(entry.getDescription());
                    return h;
                })
                .collect(Collectors.toList());

        return holidayRepository.saveAll(holidayEntities);
    }
    public boolean isWeekend(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }

    public Integer remainingWorkDaysBetweenDays(Location location, LocalDate startDate, LocalDate endDate){

        Optional<Location> loc=locationRepository.findById(location.getId());
        int count=0;
        if(loc.isPresent()){
            List<LocalDate> holidays=holidayRepository.findAllByLocationAndHolidayDateBetween(loc.get(),startDate, endDate).stream().map(Holiday::getHolidayDate).toList();

            for(LocalDate date=startDate; !date.isAfter(endDate);date=date.plusDays(1)){
                if(!isWeekend(date)&&!holidays.contains(date)){
                    count+=1;
                }
            }
            return count;
        }

        throw new LocatonDoesNotExistException("Location does not exist with id: "+location.getId());
    }
}
