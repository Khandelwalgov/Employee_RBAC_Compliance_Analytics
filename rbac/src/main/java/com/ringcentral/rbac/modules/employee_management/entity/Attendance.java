package com.ringcentral.rbac.modules.employee_management.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@ToString
@Table(name = "attendance", uniqueConstraints = {
        @UniqueConstraint(
                name = "unique_employee_daily_attendance",
                columnNames = {"employee_id", "work_date"}
        )
})
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="employee_id")
    private Employee employee;

    @Column(name="work_date", nullable = false)
    private LocalDate workDate;

    @Column(name="check_in")
    private Instant checkIn;

    @Column(name="check_out")
    private Instant checkOut;

    @Enumerated(EnumType.STRING)
    @Column(name="work_mode", nullable = false)
    private WorkMode workMode;

    @Column(name="duration_minutes")
    private Integer durationMinutes=0;
}
