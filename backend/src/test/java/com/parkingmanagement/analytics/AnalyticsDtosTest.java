package com.parkingmanagement.analytics;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class AnalyticsDtosTest {
    @Test
    void analyticsSummaryRetainsMonetaryValuesAsBigDecimal(){
        var summary=new AnalyticsDtos.Summary(2,40,20,10,5,8,12,new BigDecimal("1250.00"),new BigDecimal("18500.00"));
        assertThat(summary.todaysRevenue()).isEqualByComparingTo("1250.00");
        assertThat(summary.locations()).isEqualTo(2);
    }
}
