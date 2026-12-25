package com.parkingmanagement.support;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingReviewRepository extends JpaRepository<ParkingReview,Long> {
    List<ParkingReview> findByLocationIdAndStatusOrderByIdDesc(Long locationId,String status);
    Optional<ParkingReview> findByLocationIdAndCustomerId(Long locationId,Long customerId);
}
