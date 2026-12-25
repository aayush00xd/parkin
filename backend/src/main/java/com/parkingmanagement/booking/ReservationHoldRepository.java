package com.parkingmanagement.booking;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationHoldRepository extends JpaRepository<ReservationHold,Long> {
    Optional<ReservationHold> findByIdempotencyKey(String idempotencyKey);
    @Query("select h from ReservationHold h where h.slot.id=:slotId and h.status='HELD' and h.expiresAt>:now and h.entryAt<:exitAt and h.exitAt>:entryAt")
    List<ReservationHold> findOverlapping(@Param("slotId")Long slotId,@Param("entryAt")Instant entryAt,@Param("exitAt")Instant exitAt,@Param("now")Instant now);
    List<ReservationHold> findByStatusAndExpiresAtBefore(String status,Instant expiresAt);
}
