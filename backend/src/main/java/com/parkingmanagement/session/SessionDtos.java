package com.parkingmanagement.session;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public class SessionDtos {
    public record CheckInRequest(@NotNull Long locationId,@NotNull Long slotId,@NotBlank @Size(max=32) String registrationNumber,String qrCode,String verificationNote) {}
    public record CheckOutRequest(@NotBlank @Size(max=32) String registrationNumber,String qrCode,String verificationNote) {}
    public record SessionResponse(Long id,Long bookingId,Long locationId,Long slotId,Long vehicleId,String registrationNumber,Instant entryAt,Instant exitAt,String status,String entryMethod,String exitMethod,boolean unauthorized,String verificationNote) {}
}
