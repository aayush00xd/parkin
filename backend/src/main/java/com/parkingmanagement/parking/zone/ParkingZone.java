package com.parkingmanagement.parking.zone;

import com.parkingmanagement.parking.floor.ParkingFloor;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="parking_zones")
public class ParkingZone {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="floor_id") private ParkingFloor floor;
    @Column(nullable=false) private String code;
    private String name;
    @Column(nullable=false) private String status="ACTIVE";
    @Version private long version;
}
