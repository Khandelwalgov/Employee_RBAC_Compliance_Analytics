package com.ringcentral.rbac.modules.employee_management.entity;

import com.ringcentral.rbac.modules.auth.entity.Users;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import java.util.UUID;

@Entity
@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true)
@Table(name="employees")
public class Employee {

    @Id
    @Column(name = "id", columnDefinition = "BINARY(16)")
    @GeneratedValue
    @ToString.Include
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private Users user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private Employee manager;

    @Column(name = "first_name", nullable = false, length = 50)
    @ToString.Include
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    @ToString.Include
    private String lastName;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    @ToString.Include
    private String email;

    @Column(name = "designation", length = 50)
    private String designation;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Override
    public String toString(){

    }
}