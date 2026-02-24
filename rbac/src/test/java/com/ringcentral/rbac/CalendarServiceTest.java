package com.ringcentral.rbac;

import com.ringcentral.rbac.modules.employee_management.dto.HolidayUploadRequest;
import com.ringcentral.rbac.modules.employee_management.entity.Holiday;
import com.ringcentral.rbac.modules.employee_management.entity.Location;
import com.ringcentral.rbac.modules.employee_management.repository.HolidayRepository;
import com.ringcentral.rbac.modules.employee_management.repository.LocationRepository;
import com.ringcentral.rbac.modules.employee_management.service.CalendarService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CalendarServiceTest {
    @Mock
    private HolidayRepository holidayRepository;
    @Mock
    private LocationRepository locationRepository;

    @InjectMocks
    private CalendarService calendarService;

    private Location location;

    @BeforeEach
    public void initialise(){
        location=new Location();
        location.setId(1);
        location.setName("London");
    }
    @Test
    public void testIsWeekendFeature(){
        LocalDate monday=LocalDate.of(2026,2,23);
        LocalDate sunday= LocalDate.of(2026,2,22);
        LocalDate friday=LocalDate.of(2026,2,20);
        LocalDate saturday=LocalDate.of(2026,2,21);


        assertTrue(calendarService.isWeekend(sunday));
        assertTrue(calendarService.isWeekend(saturday));
        assertFalse(calendarService.isWeekend(friday));
        assertFalse(calendarService.isWeekend(monday));
    }

    @Test
    public void testRemainingWorkingDays(){
        LocalDate start = LocalDate.of(2026,2,23);
        LocalDate end = LocalDate.of(2026,3,3);
        Holiday holiday =  new Holiday(1L,location,LocalDate.of(2026,2,25),"test Holiday");
        when(locationRepository.findById(1)).thenReturn(Optional.of(location));
        when(holidayRepository.findAllByLocationAndHolidayDateBetween(location,start,end)).thenReturn(List.of(holiday));

        assertEquals(6,calendarService.remainingWorkDaysBetweenDays(location,start,end));

    }


    @Test
    public void testNonExistentLocation(){
        Integer invalidId=98;

        when(locationRepository.findById(98)).thenReturn(Optional.empty());
        HolidayUploadRequest holidayUploadRequest=new HolidayUploadRequest();
        RuntimeException exception=assertThrows(RuntimeException.class,()->{
            calendarService.uploadHolidays(invalidId,holidayUploadRequest);
        });
    }



}
