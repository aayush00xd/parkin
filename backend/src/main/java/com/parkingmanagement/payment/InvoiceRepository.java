package com.parkingmanagement.payment;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice,Long> {
    Optional<Invoice> findByPaymentId(Long paymentId);
}
