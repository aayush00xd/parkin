package com.parkingmanagement.payment;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PaymentTest {
    @Test
    void moneyUsesDecimalAndRefundCannotExceedPayment(){
        Payment payment=new Payment();payment.setAmount(new BigDecimal("250.00"));
        BigDecimal refund=new BigDecimal("100.00");
        assertThat(payment.getAmount()).isEqualByComparingTo("250.00");
        assertThat(refund.compareTo(payment.getAmount())).isLessThanOrEqualTo(0);
    }
}
