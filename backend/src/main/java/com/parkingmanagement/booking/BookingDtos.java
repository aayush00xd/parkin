package com.parkingmanagement.booking;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;

public class BookingDtos {
    public record HoldRequest(@NotNull Long locationId,@NotNull Long slotId,@NotNull Long vehicleId,@NotNull Instant entryAt,@NotNull Instant exitAt,@NotBlank String idempotencyKey) {}
    public record BookingRequest(@NotNull Long holdId,@NotBlank String idempotencyKey) {}
    public record CancellationRequest(@NotBlank String reason) {}
    public record HoldResponse(Long id,Long slotId,Instant entryAt,Instant exitAt,Instant expiresAt,String status) {}
    public record BookingResponse(Long id,String bookingReference,Long slotId,String status,Instant entryAt,Instant exitAt,BigDecimal estimatedAmount,String qrCode) {}
}
