package com.parkingmanagement.payment;

import com.parkingmanagement.payment.PaymentDtos.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentService service;
    public PaymentController(PaymentService service){this.service=service;}

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PaymentResponse> create(Authentication authentication,@Valid @RequestBody PaymentRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(service.createPayment(authentication,request));}

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<PaymentResponse> history(Authentication authentication){return service.history(authentication);}

    @PostMapping("/{id}/refunds")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<RefundResponse> refund(Authentication authentication,@PathVariable Long id,@Valid @RequestBody RefundRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(service.refund(authentication,id,request));}
}
