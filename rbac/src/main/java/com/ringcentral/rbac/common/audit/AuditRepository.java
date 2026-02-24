package com.ringcentral.rbac.common.audit;

import com.ringcentral.rbac.modules.audit.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditRepository extends JpaRepository<AuditLog, Long> {

    // Using the imported class name makes this much cleaner
    List<AuditLog> findAllByTargetId(String targetId);
}