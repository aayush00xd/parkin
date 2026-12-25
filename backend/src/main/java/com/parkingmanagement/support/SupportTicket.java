package com.parkingmanagement.support;

import com.parkingmanagement.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="support_tickets")
public class SupportTicket {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="ticket_number",nullable=false,unique=true) private String ticketNumber;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="customer_id") private User customer;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="assigned_agent_id") private User assignedAgent;
    @Column(nullable=false) private String category;
    @Column(nullable=false) private String priority="MEDIUM";
    @Column(nullable=false) private String subject;
    @Column(nullable=false,columnDefinition="TEXT") private String description;
    @Column(nullable=false) private String status="OPEN";
    @Column(columnDefinition="TEXT") private String resolution;
    private Integer rating;
    private String feedback;
}
