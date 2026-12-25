package com.parkingmanagement.parking.zone;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingZoneRepository extends JpaRepository<ParkingZone, Long> {
    List<ParkingZone> findByFloorIdOrderByCodeAsc(Long floorId);
    boolean existsByFloorIdAndCodeIgnoreCase(Long floorId, String code);
}
