package com.ringcentral.rbac.modules.employee_management.repository;

import com.ringcentral.rbac.modules.employee_management.entity.Delegation;
import com.ringcentral.rbac.modules.employee_management.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DelegationRepository extends JpaRepository<Delegation, Long> {
    List<Delegation> findByFromManager(Employee manager);
    List<Delegation> findByToManager(Employee manager);

    @Query("SELECT d.fromManager FROM Delegation d " +
            "WHERE d.toManager.id = :delegateId " +
            "AND :today BETWEEN d.startDate AND d.endDate")
    Optional<List<Employee>>findActiveDelegationsTo(@Param("delegateId") UUID delegateId, @Param("today") LocalDate today);


        @Query("SELECT COUNT(d) > 0 FROM Delegation d " +
                "WHERE d.fromManager = :fromManager " +
                "AND d.toManager = :toManager " +
                "AND :startDate <= d.endDate " +
                "AND :endDate >= d.startDate")
        boolean existsOverlappingDelegation(@Param("fromManager") Employee fromManager, @Param("toManager") Employee toManager, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate
        );
    @Query("SELECT COUNT(d) > 0 FROM Delegation d WHERE d.fromManager = :manager " +
            "AND :today BETWEEN d.startDate AND d.endDate")
    Boolean existsActiveDelegation(@Param("manager") Employee manager, @Param("today") LocalDate today);
    }
