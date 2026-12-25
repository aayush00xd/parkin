package com.parkingmanagement.pricing;

import com.parkingmanagement.common.exception.ApiException;
import com.parkingmanagement.parking.location.ParkingLocation;
import com.parkingmanagement.pricing.PricingDtos.EstimateResponse;
import com.parkingmanagement.session.ParkingSession;
import java.math.*;
import java.time.Duration;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class PricingService {
    private final PricingRuleRepository rules;

    public PricingService(PricingRuleRepository rules){this.rules=rules;}

    public EstimateResponse calculate(ParkingSession session){
        Instant exit=session.getExitAt()==null?Instant.now():session.getExitAt();
        long elapsedMinutes=Duration.between(session.getEntryAt(),exit).toMinutes();
        if(elapsedMinutes<0) throw new ApiException(HttpStatus.BAD_REQUEST,"Exit time cannot precede entry time");

        ParkingLocation location=session.getLocation();
        String vehicleType=session.getVehicle().getVehicleType();
        var locationRules=rules.findByLocationIdAndVehicleTypeAndActive(location.getId(),vehicleType,true);
        PricingRule rule=locationRules.isEmpty()?rules.findByVehicleTypeAndActiveOrderByLocationIdDesc(vehicleType,true).stream().filter(r->r.getLocation()==null).findFirst().orElse(null):locationRules.get(0);
        if(rule==null) rule=rules.findByVehicleTypeAndActiveOrderByLocationIdDesc(vehicleType,true).stream().findFirst().orElse(null);
        if(rule==null) throw new ApiException(HttpStatus.NOT_FOUND,"No pricing rule configured for vehicle type");

        long chargedMinutes=Math.max(0,elapsedMinutes-rule.getGraceMinutes());
        BigDecimal subtotal;
        if("DAILY".equalsIgnoreCase(rule.getBillingMode())&&rule.getDailyRate()!=null){
            long days=BigDecimal.valueOf(chargedMinutes).divide(BigDecimal.valueOf(1440),0,RoundingMode.CEILING).longValue();
            subtotal=rule.getDailyRate().multiply(BigDecimal.valueOf(days));
        }else{
            long hours=BigDecimal.valueOf(chargedMinutes).divide(BigDecimal.valueOf(60),0,RoundingMode.CEILING).longValue();
            subtotal=rule.getHourlyRate().multiply(BigDecimal.valueOf(hours));
        }
        subtotal=subtotal.setScale(2,RoundingMode.HALF_UP);
        if(rule.getMaxDailyRate()!=null&&chargedMinutes>0){
            long days=BigDecimal.valueOf(Math.max(1,chargedMinutes)).divide(BigDecimal.valueOf(1440),0,RoundingMode.CEILING).longValue();
            BigDecimal capped=rule.getMaxDailyRate().multiply(BigDecimal.valueOf(days));
            subtotal=subtotal.min(capped);
        }
        BigDecimal tax=subtotal.multiply(rule.getTaxPercent()).divide(BigDecimal.valueOf(100),2,RoundingMode.HALF_UP);
        BigDecimal total=subtotal.add(tax).setScale(2,RoundingMode.HALF_UP);
        return new EstimateResponse(session.getEntryAt(),exit,chargedMinutes,subtotal,tax,total);
    }
}
