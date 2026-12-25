package com.parkingmanagement.payment;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="refunds")
public class Refund {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="payment_id") private Payment payment;
    @Column(name="idempotency_key",nullable=false,unique=true) private String idempotencyKey;
    @Column(nullable=false,precision=12,scale=2) private BigDecimal amount;
    private String reason;
    @Column(nullable=false) private String status="PENDING";
    @Column(name="gateway_reference") private String gatewayReference;
    @Column(name="processed_at") private Instant processedAt;
}
