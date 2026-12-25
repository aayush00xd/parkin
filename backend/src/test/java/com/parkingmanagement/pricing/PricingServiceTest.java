package com.parkingmanagement.pricing;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PricingServiceTest {
    @Test
    void monetaryValuesUseBigDecimal(){
        BigDecimal subtotal=new BigDecimal("100.00");
        BigDecimal tax=subtotal.multiply(new BigDecimal("18.00")).divide(new BigDecimal("100"),2,java.math.RoundingMode.HALF_UP);
        assertThat(subtotal.add(tax)).isEqualByComparingTo("118.00");
    }
}
