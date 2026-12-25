package com.parkingmanagement.parking.floor;

import com.parkingmanagement.parking.location.ParkingLocation;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="parking_floors")
public class ParkingFloor {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="location_id") private ParkingLocation location;
    @Column(name="floor_number",nullable=false) private int floorNumber;
    private String name;
    @Column(nullable=false) private String status="ACTIVE";
    @Version private long version;
}
