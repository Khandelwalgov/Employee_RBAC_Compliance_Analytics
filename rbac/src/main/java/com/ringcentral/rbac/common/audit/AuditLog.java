package com.ringcentral.rbac.modules.audit;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import java.time.Instant;

@Entity
@Getter
@Setter
@ToString
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "action", nullable = false)
    private String action;

    @Column(name = "performed_by", length = 50)
    private String performedBy;

    @Column(name = "target_id", length = 100)
    private String targetId;

    @Column(name = "timestamp", updatable = false)
    private Instant timestamp;

    @Lob
    @Column(name = "details", columnDefinition = "TEXT")
    private String details;

    @PrePersist
    protected void onCreate() {
        this.timestamp = Instant.now();
    }
}