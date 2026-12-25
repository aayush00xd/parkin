package com.parkingmanagement.support;

import jakarta.validation.constraints.*;

public class SupportDtos {
    public record TicketRequest(@NotBlank @Size(max=40) String category,@Size(max=20) String priority,@NotBlank @Size(max=160) String subject,@NotBlank String description) {}
    public record TicketResponse(Long id,String ticketNumber,String category,String priority,String subject,String description,String status,String resolution,Integer rating,String feedback) {}
    public record TicketUpdateRequest(String status,String resolution,Long assignedAgentId) {}
    public record FeedbackRequest(@Min(1) @Max(5) int rating,@Size(max=1000) String feedback) {}
    public record ReviewRequest(@NotNull @Min(1) @Max(5) Integer rating,@Size(max=160) String title,@Size(max=2000) String comment) {}
}
