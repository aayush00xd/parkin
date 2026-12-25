package com.parkingmanagement.booking;

import com.parkingmanagement.auth.CurrentUserService;
import com.parkingmanagement.booking.BookingDtos.*;
import com.parkingmanagement.common.exception.ApiException;
import com.parkingmanagement.parking.location.ParkingLocationRepository;
import com.parkingmanagement.parking.slot.ParkingSlotRepository;
import com.parkingmanagement.vehicle.VehicleRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {
    private final ReservationHoldRepository holds;
    private final BookingRepository bookings;
    private final ParkingLocationRepository locations;
    private final ParkingSlotRepository slots;
    private final VehicleRepository vehicles;
    private final CurrentUserService currentUsers;

    public BookingService(ReservationHoldRepository holds,BookingRepository bookings,ParkingLocationRepository locations,ParkingSlotRepository slots,VehicleRepository vehicles,CurrentUserService currentUsers){
        this.holds=holds;this.bookings=bookings;this.locations=locations;this.slots=slots;this.vehicles=vehicles;this.currentUsers=currentUsers;
    }

    @Transactional
    public HoldResponse hold(Authentication authentication,HoldRequest request){
        var existingHold=holds.findByIdempotencyKey(request.idempotencyKey());
        if(existingHold.isPresent()) return toHold(existingHold.get());
        var now=Instant.now();
        if(request.entryAt().isBefore(now)||request.exitAt().isBefore(request.entryAt())||!request.exitAt().isAfter(request.entryAt())) throw new ApiException(HttpStatus.BAD_REQUEST,"Invalid entry or exit time");
        var customer=currentUsers.get(authentication);
        var location=locations.findById(request.locationId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Parking location not found"));
        var slot=slots.findById(request.slotId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Parking slot not found"));
        var vehicle=vehicles.findById(request.vehicleId()).filter(v->v.getOwner().getId().equals(customer.getId())).orElseThrow(()->new ApiException(HttpStatus.BAD_REQUEST,"Vehicle does not belong to customer"));
        if(!"AVAILABLE".equals(slot.getStatus())||!"ACTIVE".equals(location.getStatus())||!"ACTIVE".equals(vehicle.getStatus())) throw new ApiException(HttpStatus.CONFLICT,"Location, slot, or vehicle is unavailable");
        if(!holds.findOverlapping(slot.getId(),request.entryAt(),request.exitAt(),now).isEmpty()) throw new ApiException(HttpStatus.CONFLICT,"Slot is temporarily held for the requested period");
        if(!bookings.findOverlapping(slot.getId(),request.entryAt(),request.exitAt()).isEmpty()) throw new ApiException(HttpStatus.CONFLICT,"Slot is already booked for the requested period");

        var hold=new ReservationHold();hold.setLocation(location);hold.setSlot(slot);hold.setCustomer(customer);hold.setVehicle(vehicle);hold.setEntryAt(request.entryAt());hold.setExitAt(request.exitAt());hold.setExpiresAt(now.plus(Duration.ofMinutes(10)));hold.setIdempotencyKey(request.idempotencyKey());hold=holds.saveAndFlush(hold);
        slot.setStatus("RESERVED");slots.save(slot);
        return toHold(hold);
    }

    @Transactional
    public BookingResponse confirm(Authentication authentication,BookingRequest request){
        var existing=bookings.findByIdempotencyKey(request.idempotencyKey());
        if(existing.isPresent()) return toBooking(existing.get());
        var customer=currentUsers.get(authentication);
        var hold=holds.findById(request.holdId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Reservation hold not found"));
        if(!hold.getCustomer().getId().equals(customer.getId())) throw new ApiException(HttpStatus.FORBIDDEN,"Cannot confirm another customer's hold");
        if(!"HELD".equals(hold.getStatus())||hold.getExpiresAt().isBefore(Instant.now())) throw new ApiException(HttpStatus.GONE,"Reservation hold expired");
        if(!bookings.findOverlapping(hold.getSlot().getId(),hold.getEntryAt(),hold.getExitAt()).isEmpty()) throw new ApiException(HttpStatus.CONFLICT,"Slot conflict detected");

        var booking=new Booking();booking.setBookingReference("SPK-"+UUID.randomUUID().toString().replace("-","").substring(0,10).toUpperCase());booking.setLocation(hold.getLocation());booking.setSlot(hold.getSlot());booking.setCustomer(customer);booking.setVehicle(hold.getVehicle());booking.setHold(hold);booking.setEntryAt(hold.getEntryAt());booking.setExitAt(hold.getExitAt());booking.setStatus("CONFIRMED");booking.setIdempotencyKey(request.idempotencyKey());booking.setQrCode("SPKQR:"+booking.getBookingReference());booking=bookings.saveAndFlush(booking);
        hold.setStatus("CONVERTED");holds.save(hold);return toBooking(booking);
    }

    @Transactional
    public BookingResponse cancel(Authentication authentication,Long id,CancellationRequest request){
        var customer=currentUsers.get(authentication);var booking=bookings.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Booking not found"));
        if(!booking.getCustomer().getId().equals(customer.getId())) throw new ApiException(HttpStatus.FORBIDDEN,"Cannot cancel another customer's booking");
        if(!java.util.List.of("PENDING","CONFIRMED").contains(booking.getStatus())) throw new ApiException(HttpStatus.CONFLICT,"Booking cannot be cancelled");
        booking.setStatus("CANCELLED");booking.setCancellationReason(request.reason());booking.setCancelledAt(Instant.now());booking.getSlot().setStatus("AVAILABLE");slots.save(booking.getSlot());return toBooking(bookings.save(booking));
    }

    public java.util.List<BookingResponse> history(Authentication authentication){var customer=currentUsers.get(authentication);return bookings.findByCustomerIdOrderByIdDesc(customer.getId()).stream().map(this::toBooking).toList();}

    private HoldResponse toHold(ReservationHold h){return new HoldResponse(h.getId(),h.getSlot().getId(),h.getEntryAt(),h.getExitAt(),h.getExpiresAt(),h.getStatus());}
    private BookingResponse toBooking(Booking b){return new BookingResponse(b.getId(),b.getBookingReference(),b.getSlot().getId(),b.getStatus(),b.getEntryAt(),b.getExitAt(),b.getEstimatedAmount(),b.getQrCode());}
}
