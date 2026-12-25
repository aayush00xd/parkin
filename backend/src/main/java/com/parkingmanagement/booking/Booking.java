package com.parkingmanagement.booking;

import com.parkingmanagement.parking.location.ParkingLocation;
import com.parkingmanagement.parking.slot.ParkingSlot;
import com.parkingmanagement.user.entity.User;
import com.parkingmanagement.vehicle.Vehicle;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="bookings")
public class Booking {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="booking_reference",nullable=false,unique=true) private String bookingReference;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="location_id") private ParkingLocation location;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="slot_id") private ParkingSlot slot;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="customer_id") private User customer;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="vehicle_id") private Vehicle vehicle;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="hold_id") private ReservationHold hold;
    @Column(name="entry_at",nullable=false) private Instant entryAt;
    @Column(name="exit_at",nullable=false) private Instant exitAt;
    @Column(nullable=false) private String status="PENDING";
    @Column(name="cancellation_reason") private String cancellationReason;
    @Column(name="estimated_amount",precision=12,scale=2) private BigDecimal estimatedAmount;
    @Column(name="idempotency_key",nullable=false,unique=true) private String idempotencyKey;
    @Column(name="qr_code") private String qrCode;
    @Column(name="cancelled_at") private Instant cancelledAt;
}
