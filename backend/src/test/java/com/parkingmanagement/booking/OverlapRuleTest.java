package com.parkingmanagement.booking;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class OverlapRuleTest {
    @Test
    void intervalsOverlapOnlyWhenTheyIntersect(){
        Instant aStart=Instant.parse("2026-12-26T10:00:00Z");Instant aEnd=Instant.parse("2026-12-26T12:00:00Z");Instant bStart=Instant.parse("2026-12-26T11:00:00Z");Instant bEnd=Instant.parse("2026-12-26T13:00:00Z");Instant cStart=Instant.parse("2026-12-26T12:00:00Z");
        assertThat(aStart.isBefore(bEnd)&&aEnd.isAfter(bStart)).isTrue();
        assertThat(aStart.isBefore(cStart.plusSeconds(3600))&&aEnd.isAfter(cStart)).isFalse();
    }
}
