package com.parkingmanagement.parking.slot;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ParkingSlotServiceTest {
    @Test
    void slotStartsAvailableAndUsesOptimisticVersioning() {
        ParkingSlot slot = new ParkingSlot();
        slot.setSlotNumber("A-1");
        slot.setSlotType("FOUR_WHEELER");

        assertThat(slot.getStatus()).isEqualTo("AVAILABLE");
        assertThat(slot.getPricingCategory()).isEqualTo("STANDARD");
        assertThat(slot.getVersion()).isZero();
    }
}
