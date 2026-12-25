package com.parkingmanagement.parking.location;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ParkingLocationRepository extends JpaRepository<ParkingLocation, Long>, JpaSpecificationExecutor<ParkingLocation> {
    List<ParkingLocation> findByOrganizationIdAndStatus(Long organizationId, String status);
    boolean existsByNameIgnoreCaseAndOrganizationId(String name, Long organizationId);
}
