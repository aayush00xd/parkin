package com.parkingmanagement.session;

import com.parkingmanagement.booking.Booking;
import com.parkingmanagement.parking.location.ParkingLocation;
import com.parkingmanagement.parking.slot.ParkingSlot;
import com.parkingmanagement.user.entity.User;
import com.parkingmanagement.vehicle.Vehicle;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="parking_sessions")
public class ParkingSession {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="booking_id") private Booking booking;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="location_id") private ParkingLocation location;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="slot_id") private ParkingSlot slot;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="vehicle_id") private Vehicle vehicle;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="operator_id") private User operator;
    @Column(name="registration_number",nullable=false) private String registrationNumber;
    @Column(name="entry_at",nullable=false) private Instant entryAt;
    @Column(name="exit_at") private Instant exitAt;
    @Column(nullable=false) private String status="ACTIVE";
    @Column(name="entry_method",nullable=false) private String entryMethod="MANUAL";
    @Column(name="exit_method") private String exitMethod;
    @Column(name="verification_note") private String verificationNote;
    @Column(nullable=false) private boolean unauthorized;
}
