package com.parkingmanagement.pricing;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PricingRuleRepository extends JpaRepository<PricingRule,Long> {
    List<PricingRule> findByVehicleTypeAndActiveOrderByLocationIdDesc(String vehicleType,boolean active);
    List<PricingRule> findByLocationIdAndVehicleTypeAndActive(Long locationId,String vehicleType,boolean active);
}
