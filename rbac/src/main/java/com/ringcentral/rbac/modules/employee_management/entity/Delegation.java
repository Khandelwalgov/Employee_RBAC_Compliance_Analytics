package com.ringcentral.rbac.modules.employee_management.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@ToString
@Table(name="delegations")
public class Delegation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="from_manager_id",nullable = false)
    private Employee fromManager;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="to_manager_id",nullable = false)
    private Employee toManager;

    @Column(name="start_date",nullable = false)
    private LocalDate startDate;

    @Column(name="end_date",nullable = false)
    private LocalDate endDate;
    public Delegation(){}
    public Delegation( LocalDate startDate, LocalDate endDate,Employee toManager, Employee fromManager) {
        this.endDate = endDate;
        this.startDate = startDate;
        this.toManager = toManager;
        this.fromManager = fromManager;
    }
}
