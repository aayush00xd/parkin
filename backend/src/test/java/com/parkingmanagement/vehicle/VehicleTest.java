package com.parkingmanagement.vehicle;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class VehicleTest {
    @Test
    void newVehicleUsesActiveStatus() {
        Vehicle vehicle=new Vehicle();
        vehicle.setRegistrationNumber("KA01AB1234");
        vehicle.setVehicleType("FOUR_WHEELER");
        assertThat(vehicle.getStatus()).isEqualTo("ACTIVE");
        assertThat(vehicle.isPrimary()).isFalse();
        assertThat(vehicle.getVersion()).isZero();
    }
}
