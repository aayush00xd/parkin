package com.parkingmanagement.payment;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefundRepository extends JpaRepository<Refund,Long> {
    Optional<Refund> findByIdempotencyKey(String idempotencyKey);
}
