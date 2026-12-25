package com.parkingmanagement.subscription;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class SubscriptionTest {
    @Test
    void membershipPlanUsesDecimalPricing(){
        MembershipPlan plan=new MembershipPlan();plan.setName("Monthly Pass");plan.setDurationDays(30);plan.setPrice(new BigDecimal("2999.00"));plan.setDiscountPercent(new BigDecimal("10.00"));
        assertThat(plan.getPrice()).isEqualByComparingTo("2999.00");
        assertThat(plan.getDurationDays()).isEqualTo(30);
    }
}
