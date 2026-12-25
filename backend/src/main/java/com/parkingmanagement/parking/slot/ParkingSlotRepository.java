package com.parkingmanagement.parking.slot;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {
    List<ParkingSlot> findByZoneIdOrderBySlotNumberAsc(Long zoneId);
    boolean existsByZoneIdAndSlotNumberIgnoreCase(Long zoneId, String slotNumber);
}
