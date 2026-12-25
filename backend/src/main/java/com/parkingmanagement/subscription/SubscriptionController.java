package com.parkingmanagement.subscription;

import com.parkingmanagement.auth.CurrentUserService;
import com.parkingmanagement.common.exception.ApiException;
import com.parkingmanagement.parking.location.ParkingLocationRepository;
import com.parkingmanagement.subscription.SubscriptionDtos.*;
import jakarta.validation.Valid;
import java.time.*;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/subscriptions")
public class SubscriptionController {
    private final MembershipPlanRepository plans;private final SubscriptionRepository subscriptions;private final CurrentUserService currentUsers;private final ParkingLocationRepository locations;
    public SubscriptionController(MembershipPlanRepository plans,SubscriptionRepository subscriptions,CurrentUserService currentUsers,ParkingLocationRepository locations){this.plans=plans;this.subscriptions=subscriptions;this.currentUsers=currentUsers;this.locations=locations;}

    @GetMapping("/plans") public List<PlanResponse> plans(){return plans.findByActiveTrueOrderByPriceAsc().stream().map(p->new PlanResponse(p.getId(),p.getName(),p.getDescription(),p.getPlanType(),p.getDurationDays(),p.getPrice(),p.getDiscountPercent(),p.isActive())).toList();}

    @PostMapping("/plans") @PreAuthorize("hasAnyRole('SUPER_ADMIN','PARKING_ADMIN')")
    public ResponseEntity<PlanResponse> createPlan(@Valid @RequestBody PlanRequest r){var plan=new MembershipPlan();plan.setName(r.name());plan.setDescription(r.description());plan.setPlanType(r.planType().toUpperCase());plan.setDurationDays(r.durationDays());plan.setPrice(r.price());plan.setDiscountPercent(r.discountPercent()==null?java.math.BigDecimal.ZERO:r.discountPercent());plan=plans.save(plan);return ResponseEntity.status(HttpStatus.CREATED).body(new PlanResponse(plan.getId(),plan.getName(),plan.getDescription(),plan.getPlanType(),plan.getDurationDays(),plan.getPrice(),plan.getDiscountPercent(),plan.isActive()));}

    @PostMapping("/subscribe") @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<SubscriptionResponse> subscribe(Authentication authentication,@Valid @RequestBody SubscribeRequest r){var customer=currentUsers.get(authentication);var plan=plans.findById(r.planId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Membership plan not found"));var location=r.locationId()==null?null:locations.findById(r.locationId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Parking location not found"));Instant start=Instant.now();var subscription=new Subscription();subscription.setCustomer(customer);subscription.setPlan(plan);subscription.setLocation(location);subscription.setStatus("ACTIVE");subscription.setStartsAt(start);subscription.setExpiresAt(start.plus(Duration.ofDays(plan.getDurationDays())));subscription=subscriptions.save(subscription);return ResponseEntity.status(HttpStatus.CREATED).body(new SubscriptionResponse(subscription.getId(),plan.getId(),plan.getName(),subscription.getStatus(),subscription.getStartsAt(),subscription.getExpiresAt()));}

    @GetMapping("/me") @PreAuthorize("hasRole('CUSTOMER')")
    public List<SubscriptionResponse> mine(Authentication authentication){var customer=currentUsers.get(authentication);return subscriptions.findByCustomerIdOrderByIdDesc(customer.getId()).stream().map(s->new SubscriptionResponse(s.getId(),s.getPlan().getId(),s.getPlan().getName(),s.getStatus(),s.getStartsAt(),s.getExpiresAt())).toList();}
}
