package com.parkingmanagement.parking.slot;

import com.parkingmanagement.parking.zone.ParkingZone;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="parking_slots")
public class ParkingSlot {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="zone_id") private ParkingZone zone;
    @Column(name="slot_number",nullable=false) private String slotNumber;
    @Column(name="slot_type",nullable=false) private String slotType;
    @Column(nullable=false) private String status="AVAILABLE";
    @Column(name="pricing_category",nullable=false) private String pricingCategory="STANDARD";
    @Version private long version;
}
