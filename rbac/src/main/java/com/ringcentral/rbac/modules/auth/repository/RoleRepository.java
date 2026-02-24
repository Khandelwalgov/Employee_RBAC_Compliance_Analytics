package com.ringcentral.rbac.modules.auth.repository;

import com.ringcentral.rbac.modules.auth.entity.Roles;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Roles,Integer> {
    Optional<Roles> findByName(String name);
}
