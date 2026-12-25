package com.parkingmanagement.parking.floor;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingFloorRepository extends JpaRepository<ParkingFloor, Long> {
    List<ParkingFloor> findByLocationIdOrderByFloorNumberAsc(Long locationId);
    boolean existsByLocationIdAndFloorNumber(Long locationId, int floorNumber);
}
