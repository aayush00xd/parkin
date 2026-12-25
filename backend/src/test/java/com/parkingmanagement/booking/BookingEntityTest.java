package com.parkingmanagement.booking;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class BookingEntityTest {
    @Test
    void holdAndBookingUseExpectedInitialStatuses(){
        ReservationHold hold=new ReservationHold();hold.setEntryAt(Instant.now().plusSeconds(3600));hold.setExitAt(Instant.now().plusSeconds(7200));
        Booking booking=new Booking();booking.setEntryAt(hold.getEntryAt());booking.setExitAt(hold.getExitAt());
        assertThat(hold.getStatus()).isEqualTo("HELD");
        assertThat(booking.getStatus()).isEqualTo("PENDING");
    }
}
