package com.parkingmanagement.booking;

import com.parkingmanagement.booking.BookingDtos.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {
    private final BookingService service;
    public BookingController(BookingService service){this.service=service;}

    @PostMapping("/holds")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<HoldResponse> hold(Authentication authentication,@Valid @RequestBody HoldRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(service.hold(authentication,request));}

    @PostMapping("/confirm")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<BookingResponse> confirm(Authentication authentication,@Valid @RequestBody BookingRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(service.confirm(authentication,request));}

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    public BookingResponse cancel(Authentication authentication,@PathVariable Long id,@Valid @RequestBody CancellationRequest request){return service.cancel(authentication,id,request);}

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<BookingResponse> history(Authentication authentication){return service.history(authentication);}
}
