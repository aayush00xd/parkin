package com.parkingmanagement.session;

import com.parkingmanagement.auth.CurrentUserService;
import com.parkingmanagement.booking.Booking;
import com.parkingmanagement.booking.BookingRepository;
import com.parkingmanagement.common.exception.ApiException;
import com.parkingmanagement.parking.location.ParkingLocationRepository;
import com.parkingmanagement.parking.slot.ParkingSlotRepository;
import com.parkingmanagement.session.SessionDtos.*;
import com.parkingmanagement.vehicle.VehicleRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParkingSessionService {
    private final ParkingSessionRepository sessions;
    private final BookingRepository bookings;
    private final ParkingLocationRepository locations;
    private final ParkingSlotRepository slots;
    private final VehicleRepository vehicles;
    private final CurrentUserService currentUsers;

    public ParkingSessionService(ParkingSessionRepository sessions,BookingRepository bookings,ParkingLocationRepository locations,ParkingSlotRepository slots,VehicleRepository vehicles,CurrentUserService currentUsers){this.sessions=sessions;this.bookings=bookings;this.locations=locations;this.slots=slots;this.vehicles=vehicles;this.currentUsers=currentUsers;}

    @Transactional
    public SessionResponse checkIn(Authentication authentication,CheckInRequest request){
        String registration=request.registrationNumber().trim().replaceAll("\\s+"," ").toUpperCase();
        var location=locations.findById(request.locationId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Parking location not found"));
        var slot=slots.findById(request.slotId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Parking slot not found"));
        var vehicle=vehicles.findByRegistrationNumberIgnoreCase(registration).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Vehicle not registered"));
        if(sessions.findBySlotIdAndStatus(slot.getId(),"ACTIVE").isPresent()||sessions.findByVehicleIdAndStatus(vehicle.getId(),"ACTIVE").isPresent()) throw new ApiException(HttpStatus.CONFLICT,"Active session already exists");

        Booking booking=null;boolean unauthorized=false;
        if(request.qrCode()!=null&&!request.qrCode().isBlank()){booking=bookings.findByBookingReference(request.qrCode().replace("SPKQR:","")).orElse(null);if(booking==null) unauthorized=true;else if(!booking.getVehicle().getId().equals(vehicle.getId())||!booking.getSlot().getId().equals(slot.getId())||!java.util.List.of("CONFIRMED","PENDING").contains(booking.getStatus())) unauthorized=true;}
        else unauthorized=true;

        var operator=currentUsers.get(authentication);
        var session=new ParkingSession();session.setBooking(unauthorized?null:booking);session.setLocation(location);session.setSlot(slot);session.setVehicle(vehicle);session.setOperator(operator);session.setRegistrationNumber(registration);session.setEntryAt(Instant.now());session.setStatus("ACTIVE");session.setEntryMethod(request.qrCode()==null||request.qrCode().isBlank()?"MANUAL":"QR");session.setVerificationNote(request.verificationNote());session.setUnauthorized(unauthorized);
        session=sessions.save(session);slot.setStatus("OCCUPIED");slots.save(slot);if(!unauthorized&&booking!=null){booking.setStatus("CHECKED_IN");bookings.save(booking);}return SessionMapper.toResponse(session);
    }

    @Transactional
    public SessionResponse checkOut(Authentication authentication,CheckOutRequest request){
        String registration=request.registrationNumber().trim().replaceAll("\\s+"," ").toUpperCase();
        var vehicle=vehicles.findByRegistrationNumberIgnoreCase(registration).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Vehicle not registered"));
        var session=sessions.findByVehicleIdAndStatus(vehicle.getId(),"ACTIVE").orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Active parking session not found"));
        var operator=currentUsers.get(authentication);session.setOperator(operator);session.setExitAt(Instant.now());session.setStatus("COMPLETED");session.setExitMethod(request.qrCode()==null||request.qrCode().isBlank()?"MANUAL":"QR");session.setVerificationNote(request.verificationNote());
        session=sessions.save(session);var slot=session.getSlot();slot.setStatus("AVAILABLE");slots.save(slot);if(session.getBooking()!=null){session.getBooking().setStatus("COMPLETED");bookings.save(session.getBooking());}return SessionMapper.toResponse(session);
    }

    public List<SessionResponse> active(){return sessions.findByStatusOrderByEntryAtDesc("ACTIVE").stream().map(SessionMapper::toResponse).toList();}
    public List<SessionResponse> activeAtLocation(Long locationId){return sessions.findByLocationIdAndStatusOrderByEntryAtDesc(locationId,"ACTIVE").stream().map(SessionMapper::toResponse).toList();}
}
