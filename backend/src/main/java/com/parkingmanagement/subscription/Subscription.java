package com.parkingmanagement.subscription;

import com.parkingmanagement.parking.location.ParkingLocation;
import com.parkingmanagement.user.entity.User;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="subscriptions")
public class Subscription {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="customer_id") private User customer;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="plan_id") private MembershipPlan plan;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="location_id") private ParkingLocation location;
    @Column(nullable=false) private String status="PENDING";
    @Column(name="starts_at",nullable=false) private Instant startsAt;
    @Column(name="expires_at",nullable=false) private Instant expiresAt;
    @Column(name="cancelled_at") private Instant cancelledAt;
}
