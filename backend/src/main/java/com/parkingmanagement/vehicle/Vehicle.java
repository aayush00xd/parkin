package com.parkingmanagement.vehicle;

import com.parkingmanagement.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="vehicles")
public class Vehicle {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="owner_id") private User owner;
    @Column(name="registration_number",nullable=false,unique=true) private String registrationNumber;
    @Column(name="registration_country") private String registrationCountry;
    private String nickname;
    @Column(name="vehicle_type",nullable=false) private String vehicleType;
    private String model;
    private String color;
    @Column(nullable=false) private String status="ACTIVE";
    @Column(name="is_primary",nullable=false) private boolean primary;
    @Version private long version;
}
