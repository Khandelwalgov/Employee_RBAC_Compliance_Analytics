package com.ringcentral.rbac.modules.employee_management.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Entity
@Setter
@Getter
@ToString
@Table(name="holidays")
public class Holiday {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    @Column(name="holiday_date", nullable = false)
    private LocalDate holidayDate;

    @Column(name="description",length = 255)
    private String description;

    public Holiday(Long id, Location location, LocalDate holidayDate, String description) {
        this.id = id;
        this.location = location;
        this.holidayDate = holidayDate;
        this.description = description;
    }

    public Holiday(){

    }
}
