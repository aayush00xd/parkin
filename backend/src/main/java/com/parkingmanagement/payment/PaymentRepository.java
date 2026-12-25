package com.parkingmanagement.payment;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment,Long> {
    Optional<Payment> findByIdempotencyKey(String idempotencyKey);
    Optional<Payment> findByGatewayReference(String gatewayReference);
    List<Payment> findByCustomerIdOrderByIdDesc(Long customerId);
}
