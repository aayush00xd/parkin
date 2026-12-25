package com.parkingmanagement.pricing;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

public class PricingDtos {
    public record RuleRequest(Long locationId,@NotBlank String vehicleType,@NotBlank String billingMode,@NotNull @DecimalMin("0.00") BigDecimal hourlyRate,@DecimalMin("0.00") BigDecimal dailyRate,@Min(0) int graceMinutes,@DecimalMin("0.00") BigDecimal maxDailyRate,@NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal taxPercent) {}
    public record EstimateRequest(@NotNull Long locationId,@NotNull Long sessionId) {}
    public record EstimateResponse(Instant entryAt,Instant exitAt,long chargedMinutes,BigDecimal subtotal,BigDecimal taxAmount,BigDecimal totalAmount) {}
}
