package com.parkingmanagement.subscription;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipPlanRepository extends JpaRepository<MembershipPlan,Long> {
    List<MembershipPlan> findByActiveTrueOrderByPriceAsc();
}
