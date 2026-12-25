package com.parkingmanagement.vehicle;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class VehicleDtos {
    public record VehicleRequest(
        @NotBlank @Size(max=32) @Pattern(regexp="^[A-Za-z0-9 -]+$",message="Use letters, numbers, spaces, or hyphens") String registrationNumber,
        @Size(max=32) String registrationCountry,
        @Size(max=80) String nickname,
        @NotBlank @Size(max=40) String vehicleType,
        @Size(max=100) String model,
        @Size(max=50) String color,
        boolean primary) {}
    public record VehicleResponse(Long id,String registrationNumber,String registrationCountry,String nickname,String vehicleType,String model,String color,String status,boolean primary) {}
}
