package com.parkingmanagement.notification;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class RealtimeEventTest {
    @Test
    void realtimeEventContainsTypeSubjectAndTimestamp(){
        RealtimeEvent event=new RealtimeEvent("SLOT_OCCUPIED","parking",java.util.Map.of("slotId",1),Instant.now());
        assertThat(event.type()).isEqualTo("SLOT_OCCUPIED");assertThat(event.subject()).isEqualTo("parking");assertThat(event.occurredAt()).isNotNull();
    }
}
