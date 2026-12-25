package com.parkingmanagement.subscription;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

public class SubscriptionDtos {
    public record PlanRequest(@NotBlank String name,@Size(max=1000) String description,@NotBlank String planType,@Min(1) int durationDays,@NotNull @DecimalMin("0.00") BigDecimal price,@DecimalMin("0.00") @DecimalMax("100.00") BigDecimal discountPercent) {}
    public record PlanResponse(Long id,String name,String description,String planType,int durationDays,BigDecimal price,BigDecimal discountPercent,boolean active) {}
    public record SubscribeRequest(@NotNull Long planId,Long locationId) {}
    public record SubscriptionResponse(Long id,Long planId,String planName,String status,Instant startsAt,Instant expiresAt) {}
}
