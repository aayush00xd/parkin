package com.parkingmanagement.session;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingSessionRepository extends JpaRepository<ParkingSession,Long> {
    Optional<ParkingSession> findBySlotIdAndStatus(Long slotId,String status);
    Optional<ParkingSession> findByVehicleIdAndStatus(Long vehicleId,String status);
    List<ParkingSession> findByLocationIdAndStatusOrderByEntryAtDesc(Long locationId,String status);
    List<ParkingSession> findByStatusOrderByEntryAtDesc(String status);
}
