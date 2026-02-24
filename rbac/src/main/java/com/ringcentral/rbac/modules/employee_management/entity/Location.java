package com.ringcentral.rbac.modules.employee_management.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Entity
@Getter
@Setter
@ToString
@Table(name="locations")
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private Integer id;

    @Column(name="name",nullable = false, length = 100)
    private String name;

    @Column(name="timezone_id", nullable = false, length=50)
    private String timezoneId;

    @Column(name="is_remote_allowed", nullable = false)
    private Boolean isRemoteAllowed = false;

    @OneToMany(mappedBy = "location", cascade = CascadeType.ALL)
    private List<Holiday> holidays;

}
