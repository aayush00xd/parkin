package com.parkingmanagement.parking.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

public class ParkingDtos {
    public record OrganizationRequest(@NotBlank @Size(max=160) String name, @NotBlank @Size(max=40) String code) {}
    public record OrganizationResponse(Long id, String name, String code, String status) {}
    public record LocationRequest(@NotNull Long organizationId, @NotBlank @Size(max=160) String name,
        @NotBlank @Size(max=255) String address, @NotBlank @Size(max=100) String city,
        @NotBlank @Size(max=100) String state, @NotBlank @Size(max=20) String pinCode,
        BigDecimal latitude, BigDecimal longitude, @Size(max=2000) String description,
        LocalTime openingTime, LocalTime closingTime, @Size(max=32) String contactPhone,
        @Email @Size(max=254) String contactEmail, @NotBlank String parkingType,
        List<String> supportedVehicleTypes, List<String> facilities,
        @Size(max=64) String timezone, @Min(0) int totalCapacity) {}
    public record LocationResponse(Long id, Long organizationId, String name, String address, String city,
        String state, String pinCode, BigDecimal latitude, BigDecimal longitude, String description,
        LocalTime openingTime, LocalTime closingTime, String contactPhone, String contactEmail,
        String parkingType, String status, int totalCapacity, int availableCapacity) {}
    public record FloorRequest(@NotNull Long locationId, @Min(0) int floorNumber, @Size(max=80) String name) {}
    public record FloorResponse(Long id, Long locationId, int floorNumber, String name, String status) {}
    public record ZoneRequest(@NotNull Long floorId, @NotBlank @Size(max=40) String code, @Size(max=80) String name) {}
    public record ZoneResponse(Long id, Long floorId, String code, String name, String status) {}
    public record SlotRequest(@NotNull Long zoneId, @NotBlank @Size(max=40) String slotNumber,
        @NotBlank @Size(max=40) String slotType, @Size(max=40) String pricingCategory) {}
    public record SlotResponse(Long id, Long zoneId, String slotNumber, String slotType, String status, String pricingCategory) {}
    public record BulkSlotRequest(@NotNull Long zoneId, @NotBlank @Size(max=40) String prefix,
        @Min(1) int start, @Min(1) int count, @NotBlank String slotType, @Size(max=40) String pricingCategory) {}
}
