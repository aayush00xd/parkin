package com.parkingmanagement.parking.location;

import com.parkingmanagement.organization.Organization;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalTime;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="parking_locations")
public class ParkingLocation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="organization_id") private Organization organization;
    @Column(nullable=false) private String name;
    @Column(nullable=false) private String address;
    @Column(nullable=false) private String city;
    @Column(nullable=false) private String state;
    @Column(name="pin_code",nullable=false) private String pinCode;
    @Column(precision=10,scale=7) private BigDecimal latitude;
    @Column(precision=10,scale=7) private BigDecimal longitude;
    private String description;
    @Column(name="opening_time") private LocalTime openingTime;
    @Column(name="closing_time") private LocalTime closingTime;
    @Column(name="contact_phone") private String contactPhone;
    @Column(name="contact_email") private String contactEmail;
    @Column(name="parking_type",nullable=false) private String parkingType;
    @Column(name="supported_vehicle_types",columnDefinition="json") private String supportedVehicleTypes;
    @Column(columnDefinition="json") private String facilities;
    @Column(nullable=false) private String timezone = "Asia/Kolkata";
    @Column(nullable=false) private String status="ACTIVE";
    @Column(name="total_capacity",nullable=false) private int totalCapacity;
    @Column(name="available_capacity",nullable=false) private int availableCapacity;
    @Version private long version;
}
