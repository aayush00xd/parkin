package com.parkingmanagement.pricing;

import com.parkingmanagement.common.exception.ApiException;
import com.parkingmanagement.parking.location.ParkingLocationRepository;
import com.parkingmanagement.pricing.PricingDtos.*;
import com.parkingmanagement.session.ParkingSessionRepository;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pricing")
public class PricingController {
    private final PricingService pricing;
    private final PricingRuleRepository rules;
    private final ParkingLocationRepository locations;
    private final ParkingSessionRepository sessions;

    public PricingController(PricingService pricing,PricingRuleRepository rules,ParkingLocationRepository locations,ParkingSessionRepository sessions){this.pricing=pricing;this.rules=rules;this.locations=locations;this.sessions=sessions;}

    @PostMapping("/rules")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PARKING_ADMIN')")
    public ResponseEntity<PricingRule> createRule(@Valid @RequestBody RuleRequest r){
        PricingRule rule=new PricingRule();if(r.locationId()!=null)rule.setLocation(locations.findById(r.locationId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Parking location not found")));rule.setVehicleType(r.vehicleType().toUpperCase());rule.setBillingMode(r.billingMode().toUpperCase());rule.setHourlyRate(r.hourlyRate());rule.setDailyRate(r.dailyRate());rule.setGraceMinutes(r.graceMinutes());rule.setMaxDailyRate(r.maxDailyRate());rule.setTaxPercent(r.taxPercent());rule=rules.save(rule);return ResponseEntity.status(HttpStatus.CREATED).body(rule);
    }

    @PostMapping("/estimate")
    @PreAuthorize("hasAnyRole('CUSTOMER','PARKING_OPERATOR','PARKING_ADMIN','SUPER_ADMIN')")
    public EstimateResponse estimate(@Valid @RequestBody EstimateRequest r){var session=sessions.findById(r.sessionId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Parking session not found"));return pricing.calculate(session);}
}
