package com.parkingmanagement.subscription;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionRepository extends JpaRepository<Subscription,Long> {
    List<Subscription> findByCustomerIdOrderByIdDesc(Long customerId);
}
