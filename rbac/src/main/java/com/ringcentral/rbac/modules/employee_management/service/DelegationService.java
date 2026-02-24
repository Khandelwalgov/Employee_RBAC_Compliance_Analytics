package com.ringcentral.rbac.modules.employee_management.service;

import com.ringcentral.rbac.common.exception_handling.exceptions.DelegationNotAllowedException;
import com.ringcentral.rbac.common.exception_handling.exceptions.StartDateCanNotBeAfterEndDateException;
import com.ringcentral.rbac.common.exception_handling.exceptions.TimePeriodOverlapsWithExistingException;
import com.ringcentral.rbac.modules.employee_management.entity.Delegation;
import com.ringcentral.rbac.modules.employee_management.repository.DelegationRepository;
import com.ringcentral.rbac.modules.employee_management.entity.Employee;
import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class DelegationService {

    private DelegationRepository delegationRepository;
    private EmployeeService employeeService;


    public DelegationService(DelegationRepository delegationRepository, EmployeeService employeeService) {
        this.delegationRepository = delegationRepository;
        this.employeeService=employeeService;
    }

    @PreAuthorize("hasAnyRole('ROLE_HR','ROLE_MANAGER')")
    @Transactional
    public Delegation addNewDelegation(UUID idFrom, UUID idTo, LocalDate startDate, LocalDate endDate){
        Employee fromManager=employeeService.getUserById(idFrom);
        Employee toManager=employeeService.getUserById(idTo);
        boolean isHr = SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_HR"));

        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();

        if (!isHr && !fromManager.getUser().getUsername().equals(currentUser)) {
            throw new DelegationNotAllowedException("You can only delegate your own authority.");
        }
        if(endDate.isBefore(startDate)){
            throw new StartDateCanNotBeAfterEndDateException("Start Date can not be after End Date");
        }
        Delegation delegation = new Delegation(startDate,endDate,toManager,fromManager);
        if(!delegationRepository.existsOverlappingDelegation(fromManager,toManager, startDate, endDate)){
            return delegationRepository.save(delegation);
        }
        throw new TimePeriodOverlapsWithExistingException("There exists an entry with overlapping delegated periods");
    }

    public Boolean existsActiveDelegation(Employee manager){
        return delegationRepository.existsActiveDelegation(manager, LocalDate.now());
    }


}
