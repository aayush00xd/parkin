package com.parkingmanagement.support;

import com.parkingmanagement.auth.CurrentUserService;
import com.parkingmanagement.common.exception.ApiException;
import com.parkingmanagement.support.SupportDtos.*;
import com.parkingmanagement.user.repository.UserRepository;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/support")
public class SupportController {
    private final SupportTicketRepository tickets;private final ParkingReviewRepository reviews;private final CurrentUserService currentUsers;private final com.parkingmanagement.parking.location.ParkingLocationRepository locations;private final UserRepository users;
    public SupportController(SupportTicketRepository tickets,ParkingReviewRepository reviews,CurrentUserService currentUsers,com.parkingmanagement.parking.location.ParkingLocationRepository locations,UserRepository users){this.tickets=tickets;this.reviews=reviews;this.currentUsers=currentUsers;this.locations=locations;this.users=users;}

    @PostMapping("/tickets") @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<TicketResponse> create(Authentication authentication,@Valid @RequestBody TicketRequest r){var customer=currentUsers.get(authentication);var ticket=new SupportTicket();ticket.setTicketNumber("TKT-"+UUID.randomUUID().toString().replace("-","").substring(0,10).toUpperCase());ticket.setCustomer(customer);ticket.setCategory(r.category().toUpperCase());ticket.setPriority(r.priority()==null?"MEDIUM":r.priority().toUpperCase());ticket.setSubject(r.subject());ticket.setDescription(r.description());ticket=tickets.save(ticket);return ResponseEntity.status(HttpStatus.CREATED).body(toTicket(ticket));}

    @GetMapping("/tickets/me") @PreAuthorize("hasRole('CUSTOMER')")
    public List<TicketResponse> mine(Authentication authentication){var customer=currentUsers.get(authentication);return tickets.findByCustomerIdOrderByIdDesc(customer.getId()).stream().map(this::toTicket).toList();}

    @GetMapping("/tickets") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SUPPORT_AGENT','PARKING_ADMIN')")
    public List<TicketResponse> all(){return tickets.findAllByOrderByIdDesc().stream().map(this::toTicket).toList();}

    @PatchMapping("/tickets/{id}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','SUPPORT_AGENT','PARKING_ADMIN')")
    public TicketResponse update(@PathVariable Long id,@Valid @RequestBody TicketUpdateRequest r){var ticket=tickets.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Support ticket not found"));if(r.status()!=null)ticket.setStatus(r.status().toUpperCase());if(r.resolution()!=null)ticket.setResolution(r.resolution());if(r.assignedAgentId()!=null)ticket.setAssignedAgent(users.findById(r.assignedAgentId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Support agent not found")));return toTicket(tickets.save(ticket));}

    @PostMapping("/tickets/{id}/feedback") @PreAuthorize("hasRole('CUSTOMER')")
    public TicketResponse feedback(Authentication authentication,@PathVariable Long id,@Valid @RequestBody FeedbackRequest r){var customer=currentUsers.get(authentication);var ticket=tickets.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Support ticket not found"));if(!ticket.getCustomer().getId().equals(customer.getId()))throw new ApiException(HttpStatus.FORBIDDEN,"Cannot rate another customer's ticket");ticket.setRating(r.rating());ticket.setFeedback(r.feedback());return toTicket(tickets.save(ticket));}

    @PostMapping("/locations/{locationId}/reviews") @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> review(Authentication authentication,@PathVariable Long locationId,@Valid @RequestBody ReviewRequest r){var customer=currentUsers.get(authentication);var location=locations.findById(locationId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Parking location not found"));var review=reviews.findByLocationIdAndCustomerId(locationId,customer.getId()).orElse(new ParkingReview());review.setLocation(location);review.setCustomer(customer);review.setRating(r.rating());review.setTitle(r.title());review.setComment(r.comment());reviews.save(review);return ResponseEntity.status(HttpStatus.CREATED).body(review);}

    private TicketResponse toTicket(SupportTicket t){return new TicketResponse(t.getId(),t.getTicketNumber(),t.getCategory(),t.getPriority(),t.getSubject(),t.getDescription(),t.getStatus(),t.getResolution(),t.getRating(),t.getFeedback());}
}
