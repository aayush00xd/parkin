package com.parkingmanagement.payment;

import com.parkingmanagement.booking.Booking;
import com.parkingmanagement.session.ParkingSession;
import com.parkingmanagement.user.entity.User;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="payments")
public class Payment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="booking_id") private Booking booking;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="parking_session_id") private ParkingSession parkingSession;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="customer_id") private User customer;
    @Column(nullable=false) private String gateway;
    @Column(name="gateway_reference") private String gatewayReference;
    @Column(name="idempotency_key",nullable=false,unique=true) private String idempotencyKey;
    @Column(nullable=false,precision=12,scale=2) private BigDecimal amount;
    @Column(nullable=false) private String currency="INR";
    @Column(nullable=false) private String status="PENDING";
    @Column(name="paid_at") private Instant paidAt;
}
