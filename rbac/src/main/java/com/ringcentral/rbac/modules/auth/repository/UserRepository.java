package com.ringcentral.rbac.modules.auth.repository;


import com.ringcentral.rbac.modules.auth.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<Users,Long> {
    Optional<Users> findByUsername(String username);
}
