package com.parkingmanagement.booking;

import com.parkingmanagement.parking.location.ParkingLocation;
import com.parkingmanagement.parking.slot.ParkingSlot;
import com.parkingmanagement.user.entity.User;
import com.parkingmanagement.vehicle.Vehicle;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="reservation_holds")
public class ReservationHold {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="location_id") private ParkingLocation location;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="slot_id") private ParkingSlot slot;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="customer_id") private User customer;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="vehicle_id") private Vehicle vehicle;
    @Column(name="entry_at",nullable=false) private Instant entryAt;
    @Column(name="exit_at",nullable=false) private Instant exitAt;
    @Column(nullable=false) private String status="HELD";
    @Column(name="expires_at",nullable=false) private Instant expiresAt;
    @Column(name="idempotency_key",nullable=false,unique=true) private String idempotencyKey;
}
