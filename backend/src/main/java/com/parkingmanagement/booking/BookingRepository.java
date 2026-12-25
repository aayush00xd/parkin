package com.parkingmanagement.booking;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking,Long> {
    Optional<Booking> findByIdempotencyKey(String idempotencyKey);
    Optional<Booking> findByBookingReference(String bookingReference);
    List<Booking> findByCustomerIdOrderByIdDesc(Long customerId);
    @Query("select b from Booking b where b.slot.id=:slotId and b.status in ('PENDING','CONFIRMED','CHECKED_IN') and b.entryAt<:exitAt and b.exitAt>:entryAt")
    List<Booking> findOverlapping(@Param("slotId")Long slotId,@Param("entryAt")Instant entryAt,@Param("exitAt")Instant exitAt);
}
