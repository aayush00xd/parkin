package com.parkingmanagement.vehicle;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle,Long> {
    List<Vehicle> findByOwnerIdAndStatusOrderByIdDesc(Long ownerId,String status);
    Optional<Vehicle> findByIdAndOwnerId(Long id,Long ownerId);
    Optional<Vehicle> findByRegistrationNumberIgnoreCase(String registrationNumber);
    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);
    long countByOwnerIdAndStatus(Long ownerId,String status);
}
