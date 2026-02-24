package com.ringcentral.rbac.modules.employee_management.service;

import com.ringcentral.rbac.common.exception_handling.exceptions.LocatonDoesNotExistException;
import com.ringcentral.rbac.modules.employee_management.entity.Location;
import com.ringcentral.rbac.modules.employee_management.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LocationService {
    private LocationRepository locationRepository;

    @Autowired
    public LocationService(LocationRepository theLocationRepository){
        locationRepository=theLocationRepository;
    }

    public Location findByLocationId(Integer id){
        Optional<Location> location=locationRepository.findById(id);
        if(location.isPresent()){
            return location.get();
        }
        throw new LocatonDoesNotExistException("Couldnt find Location with Id: "+id);
    }
}
