package com.parkingmanagement.payment;

import com.parkingmanagement.auth.CurrentUserService;
import com.parkingmanagement.common.exception.ApiException;
import com.parkingmanagement.payment.PaymentDtos.*;
import com.parkingmanagement.session.ParkingSessionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {
    private final PaymentRepository payments;
    private final RefundRepository refunds;
    private final InvoiceRepository invoices;
    private final ParkingSessionRepository sessions;
    private final CurrentUserService currentUsers;

    public PaymentService(PaymentRepository payments,RefundRepository refunds,InvoiceRepository invoices,ParkingSessionRepository sessions,CurrentUserService currentUsers){this.payments=payments;this.refunds=refunds;this.invoices=invoices;this.sessions=sessions;this.currentUsers=currentUsers;}

    @Transactional
    public PaymentResponse createPayment(Authentication authentication,PaymentRequest request){
        String key=request.idempotencyKey()==null||request.idempotencyKey().isBlank()?UUID.randomUUID().toString():request.idempotencyKey();
        var duplicate=payments.findByIdempotencyKey(key);if(duplicate.isPresent())return toPayment(duplicate.get());
        var customer=currentUsers.get(authentication);
        var session=sessions.findById(request.parkingSessionId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Parking session not found"));
        if(!session.getVehicle().getOwner().getId().equals(customer.getId())) throw new ApiException(HttpStatus.FORBIDDEN,"Payment does not belong to customer");

        var payment=new Payment();payment.setParkingSession(session);payment.setCustomer(customer);payment.setGateway("MOCK");payment.setGatewayReference("MOCK-"+UUID.randomUUID().toString().replace("-","").substring(0,16).toUpperCase());payment.setIdempotencyKey(key);payment.setAmount(request.amount().setScale(2,java.math.RoundingMode.HALF_UP));payment.setStatus("SUCCEEDED");payment.setPaidAt(Instant.now());payment=payments.saveAndFlush(payment);

        BigDecimal subtotal=request.amount().divide(BigDecimal.ONE.add(new BigDecimal("0.18")),2,java.math.RoundingMode.HALF_UP);BigDecimal tax=request.amount().subtract(subtotal);
        var invoice=new Invoice();invoice.setInvoiceNumber("INV-"+UUID.randomUUID().toString().replace("-","").substring(0,12).toUpperCase());invoice.setPayment(payment);invoice.setCustomer(customer);invoice.setSubtotal(subtotal);invoice.setTaxAmount(tax);invoice.setTotalAmount(request.amount());invoice=invoices.save(invoice);
        return toPayment(payment);
    }

    @Transactional
    public RefundResponse refund(Authentication authentication,Long paymentId,RefundRequest request){
        String key=request.idempotencyKey()==null||request.idempotencyKey().isBlank()?UUID.randomUUID().toString():request.idempotencyKey();
        var duplicate=refunds.findByIdempotencyKey(key);if(duplicate.isPresent())return toRefund(duplicate.get());
        var customer=currentUsers.get(authentication);var payment=payments.findById(paymentId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Payment not found"));
        if(!payment.getCustomer().getId().equals(customer.getId()))throw new ApiException(HttpStatus.FORBIDDEN,"Refund does not belong to customer");
        if(request.amount().compareTo(payment.getAmount())>0)throw new ApiException(HttpStatus.BAD_REQUEST,"Refund amount exceeds payment amount");
        var refund=new Refund();refund.setPayment(payment);refund.setIdempotencyKey(key);refund.setAmount(request.amount().setScale(2,java.math.RoundingMode.HALF_UP));refund.setReason(request.reason());refund.setStatus("SUCCEEDED");refund.setGatewayReference("MOCK-RF-"+UUID.randomUUID().toString().replace("-","").substring(0,12).toUpperCase());refund.setProcessedAt(Instant.now());refund=refunds.save(refund);return toRefund(refund);
    }

    public java.util.List<PaymentResponse> history(Authentication authentication){var customer=currentUsers.get(authentication);return payments.findByCustomerIdOrderByIdDesc(customer.getId()).stream().map(this::toPayment).toList();}

    private PaymentResponse toPayment(Payment p){var invoice=invoices.findByPaymentId(p.getId()).orElse(null);return new PaymentResponse(p.getId(),p.getGatewayReference(),p.getAmount(),p.getCurrency(),p.getStatus(),invoice==null?null:invoice.getInvoiceNumber());}
    private RefundResponse toRefund(Refund r){return new RefundResponse(r.getId(),r.getAmount(),r.getStatus(),r.getGatewayReference());}
}
