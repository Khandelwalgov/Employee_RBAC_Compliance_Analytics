package com.ringcentral.rbac.modules.employee_management.repository;

import com.ringcentral.rbac.modules.employee_management.entity.Employee; // Ensure this matches your actual path
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    Optional<Employee> findByUser_Username(String username);
    Optional<Employee> findByEmail(String email);
    @Query(value = """
        WITH RECURSIVE employee_hierarchy AS (
            SELECT *, 1 AS depth 
            FROM employees 
            WHERE manager_id = :managerId
            UNION ALL
            SELECT e.*, eh.depth + 1
            FROM employees e
            INNER JOIN employee_hierarchy eh ON e.manager_id = eh.id
            WHERE eh.depth < 10 -- Safety limit: max 10 levels of management
        )
        SELECT id, user_id, manager_id, location_id, first_name, last_name, email, designation, is_active 
        FROM employee_hierarchy
        """, nativeQuery = true)
    List<Employee> findAllReportsRecursive(@Param("managerId") UUID managerId);
}