package com.parkingmanagement.session;

import com.parkingmanagement.session.SessionDtos.SessionResponse;

public final class SessionMapper {
    private SessionMapper(){}
    public static SessionResponse toResponse(ParkingSession s){
        return new SessionResponse(s.getId(),s.getBooking()==null?null:s.getBooking().getId(),s.getLocation().getId(),s.getSlot().getId(),s.getVehicle().getId(),s.getRegistrationNumber(),s.getEntryAt(),s.getExitAt(),s.getStatus(),s.getEntryMethod(),s.getExitMethod(),s.isUnauthorized(),s.getVerificationNote());
    }
}
