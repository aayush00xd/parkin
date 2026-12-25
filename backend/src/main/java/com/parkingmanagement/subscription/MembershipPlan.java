package com.parkingmanagement.subscription;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="membership_plans")
public class MembershipPlan {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,unique=true) private String name;
    private String description;
    @Column(name="plan_type",nullable=false) private String planType;
    @Column(name="duration_days",nullable=false) private int durationDays;
    @Column(nullable=false,precision=12,scale=2) private BigDecimal price;
    @Column(name="discount_percent",nullable=false,precision=5,scale=2) private BigDecimal discountPercent=BigDecimal.ZERO;
    @Column(nullable=false) private boolean active=true;
}
