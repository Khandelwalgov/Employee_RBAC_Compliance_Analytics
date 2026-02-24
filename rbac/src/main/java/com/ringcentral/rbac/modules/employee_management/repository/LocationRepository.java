package com.ringcentral.rbac.modules.employee_management.repository;

import com.ringcentral.rbac.modules.employee_management.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocationRepository extends JpaRepository<Location, Integer> {
}