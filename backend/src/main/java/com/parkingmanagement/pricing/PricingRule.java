package com.parkingmanagement.pricing;

import com.parkingmanagement.parking.location.ParkingLocation;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="pricing_rules")
public class PricingRule {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="location_id") private ParkingLocation location;
    @Column(name="vehicle_type",nullable=false) private String vehicleType;
    @Column(name="billing_mode",nullable=false) private String billingMode="HOURLY";
    @Column(name="hourly_rate",nullable=false,precision=12,scale=2) private BigDecimal hourlyRate;
    @Column(name="daily_rate",precision=12,scale=2) private BigDecimal dailyRate;
    @Column(name="grace_minutes",nullable=false) private int graceMinutes=15;
    @Column(name="max_daily_rate",precision=12,scale=2) private BigDecimal maxDailyRate;
    @Column(name="tax_percent",nullable=false,precision=5,scale=2) private BigDecimal taxPercent= new BigDecimal("18.00");
    @Column(nullable=false) private boolean active=true;
}
