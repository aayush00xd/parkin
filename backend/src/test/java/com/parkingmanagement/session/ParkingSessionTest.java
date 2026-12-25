package com.parkingmanagement.session;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class ParkingSessionTest {
    @Test
    void newSessionTracksActualEntryIndependently(){
        ParkingSession session=new ParkingSession();session.setEntryAt(Instant.now());session.setRegistrationNumber("KA01AB1234");session.setEntryMethod("QR");
        assertThat(session.getStatus()).isEqualTo("ACTIVE");
        assertThat(session.getExitAt()).isNull();
        assertThat(session.getEntryMethod()).isEqualTo("QR");
        assertThat(session.isUnauthorized()).isFalse();
    }
}
