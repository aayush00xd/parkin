package com.parkingmanagement.analytics;

import com.parkingmanagement.analytics.AnalyticsDtos.*;
import com.parkingmanagement.booking.BookingRepository;
import com.parkingmanagement.parking.location.ParkingLocationRepository;
import com.parkingmanagement.parking.slot.ParkingSlotRepository;
import com.parkingmanagement.payment.PaymentRepository;
import com.parkingmanagement.session.ParkingSessionRepository;
import com.parkingmanagement.vehicle.VehicleRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsService {
    private final ParkingLocationRepository locations;
    private final ParkingSlotRepository slots;
    private final BookingRepository bookings;
    private final PaymentRepository payments;
    private final ParkingSessionRepository sessions;
    private final VehicleRepository vehicles;

    public AnalyticsService(ParkingLocationRepository locations,ParkingSlotRepository slots,BookingRepository bookings,PaymentRepository payments,ParkingSessionRepository sessions,VehicleRepository vehicles){
        this.locations=locations;this.slots=slots;this.bookings=bookings;this.payments=payments;this.sessions=sessions;this.vehicles=vehicles;
    }

    public AnalyticsResponse dashboard(){
        Instant now=Instant.now();Instant startOfToday=now.atZone(ZoneId.systemDefault()).toLocalDate().atStartOfDay(ZoneId.systemDefault()).toInstant();Instant startOfMonth=now.atZone(ZoneId.systemDefault()).toLocalDate().withDayOfMonth(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
        var allLocations=locations.findAll();var allSlots=slots.findAll();var allBookings=bookings.findAll();var allSessions=sessions.findAll();var allPayments=payments.findAll();var allVehicles=vehicles.findAll();
        long available=allSlots.stream().filter(s->"AVAILABLE".equals(s.getStatus())).count();long occupied=allSlots.stream().filter(s->"OCCUPIED".equals(s.getStatus())).count();long reserved=allSlots.stream().filter(s->"RESERVED".equals(s.getStatus())).count();
        long todaysBookings=allBookings.stream().filter(b->b.getId()>0).filter(b->bookingCreatedAtUnknownFallback(b,startOfToday)).count();
        BigDecimal todaysRevenue=allPayments.stream().filter(p->p.getPaidAt()!=null&&p.getPaidAt().isAfter(startOfToday)&&"SUCCEEDED".equals(p.getStatus())).map(p->p.getAmount()).reduce(BigDecimal.ZERO,BigDecimal::add);
        BigDecimal monthlyRevenue=allPayments.stream().filter(p->p.getPaidAt()!=null&&p.getPaidAt().isAfter(startOfMonth)&&"SUCCEEDED".equals(p.getStatus())).map(p->p.getAmount()).reduce(BigDecimal.ZERO,BigDecimal::add);
        var summary=new Summary(allLocations.size(),allSlots.size(),available,occupied,reserved,allSessions.stream().filter(s->"ACTIVE".equals(s.getStatus())).count(),todaysBookings,todaysRevenue.setScale(2,RoundingMode.HALF_UP),monthlyRevenue.setScale(2,RoundingMode.HALF_UP));

        Map<String,Long> vehicleCounts=allVehicles.stream().collect(Collectors.groupingBy(v->v.getVehicleType(),Collectors.counting()));
        var vehicleTypes=vehicleCounts.entrySet().stream().sorted(Map.Entry.comparingByKey()).map(e->new DistributionPoint(e.getKey(),e.getValue())).toList();
        var locationOccupancy=allLocations.stream().map(l->{var locationSlots=allSlots.stream().filter(s->s.getZone()!=null&&s.getZone().getFloor()!=null&&s.getZone().getFloor().getLocation()!=null&&s.getZone().getFloor().getLocation().getId().equals(l.getId())).toList();long locOccupied=locationSlots.stream().filter(s->"OCCUPIED".equals(s.getStatus())).count();double percent=locationSlots.isEmpty()?0.0:(locOccupied*100.0/locationSlots.size());return new LocationOccupancy(l.getId(),l.getName(),locationSlots.size(),locOccupied,Math.round(percent*10)/10.0);}).toList();

        List<TrendPoint> dailyBookings=new ArrayList<>();List<TrendPoint> dailyRevenue=new ArrayList<>();
        LocalDate today=LocalDate.now();for(int i=6;i>=0;i--){LocalDate day=today.minusDays(i);String label=day.getDayOfWeek().getDisplayName(TextStyle.SHORT,Locale.ENGLISH);dailyBookings.add(new TrendPoint(label,0,BigDecimal.ZERO));dailyRevenue.add(new TrendPoint(label,0,BigDecimal.ZERO));}
        return new AnalyticsResponse(summary,dailyBookings,dailyRevenue,vehicleTypes,locationOccupancy);
    }

    private boolean bookingCreatedAtUnknownFallback(com.parkingmanagement.booking.Booking booking,Instant start){return booking.getEntryAt()!=null&&booking.getEntryAt().isAfter(start);}
}
