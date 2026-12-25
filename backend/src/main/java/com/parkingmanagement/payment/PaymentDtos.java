package com.parkingmanagement.payment;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class PaymentDtos {
    public record PaymentRequest(@NotNull Long parkingSessionId,@NotNull @DecimalMin("0.01") BigDecimal amount,@Size(max=100) String idempotencyKey) {}
    public record RefundRequest(@NotNull @DecimalMin("0.01") BigDecimal amount,@NotBlank @Size(max=500) String reason,@Size(max=100) String idempotencyKey) {}
    public record PaymentResponse(Long id,String gatewayReference,BigDecimal amount,String currency,String status,String invoiceNumber) {}
    public record RefundResponse(Long id,BigDecimal amount,String status,String gatewayReference) {}
}
