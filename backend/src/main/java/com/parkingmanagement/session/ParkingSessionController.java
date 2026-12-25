package com.parkingmanagement.session;

import com.parkingmanagement.session.SessionDtos.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/parking-sessions")
public class ParkingSessionController {
    private final ParkingSessionService service;
    public ParkingSessionController(ParkingSessionService service){this.service=service;}

    @PostMapping("/check-in")
    @PreAuthorize("hasAnyRole('PARKING_OPERATOR','SECURITY_GUARD','PARKING_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<SessionResponse> checkIn(Authentication authentication,@Valid @RequestBody CheckInRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(service.checkIn(authentication,request));}

    @PostMapping("/check-out")
    @PreAuthorize("hasAnyRole('PARKING_OPERATOR','SECURITY_GUARD','PARKING_ADMIN','SUPER_ADMIN')")
    public SessionResponse checkOut(Authentication authentication,@Valid @RequestBody CheckOutRequest request){return service.checkOut(authentication,request);}

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('PARKING_OPERATOR','SECURITY_GUARD','PARKING_ADMIN','SUPER_ADMIN')")
    public List<SessionResponse> active(){return service.active();}
}
