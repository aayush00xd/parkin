package com.parkingmanagement.analytics;

import java.math.BigDecimal;
import java.util.List;

public class AnalyticsDtos {
    public record Summary(long locations,long slots,long availableSlots,long occupiedSlots,long reservedSlots,long activeSessions,long todaysBookings,BigDecimal todaysRevenue,BigDecimal monthlyRevenue) {}
    public record TrendPoint(String label,long bookings,BigDecimal revenue) {}
    public record DistributionPoint(String label,long value) {}
    public record LocationOccupancy(Long locationId,String name,long totalSlots,long occupiedSlots,double occupancyPercent) {}
    public record AnalyticsResponse(Summary summary,List<TrendPoint> dailyBookings,List<TrendPoint> dailyRevenue,List<DistributionPoint> vehicleTypes,List<LocationOccupancy> locations) {}
}
