package com.parkingmanagement.booking;

import java.time.Instant;
import java.util.List;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@EnableScheduling
public class HoldCleanupScheduler {
    private final ReservationHoldRepository holds;
    private final com.parkingmanagement.parking.slot.ParkingSlotRepository slots;

    public HoldCleanupScheduler(ReservationHoldRepository holds,com.parkingmanagement.parking.slot.ParkingSlotRepository slots){this.holds=holds;this.slots=slots;}

    @Scheduled(fixedDelayString="${app.booking.cleanup-delay-ms:60000}")
    @Transactional
    public void expireStaleHolds(){
        List<ReservationHold> expired=holds.findByStatusAndExpiresAtBefore("HELD",Instant.now());
        expired.forEach(hold->{hold.setStatus("EXPIRED");var slot=hold.getSlot();if("RESERVED".equals(slot.getStatus())){slot.setStatus("AVAILABLE");slots.save(slot);}});
        holds.saveAll(expired);
    }
}
