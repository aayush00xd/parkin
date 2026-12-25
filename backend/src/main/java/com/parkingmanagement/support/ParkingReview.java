package com.parkingmanagement.support;

import com.parkingmanagement.parking.location.ParkingLocation;
import com.parkingmanagement.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="parking_reviews")
public class ParkingReview {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="location_id") private ParkingLocation location;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="customer_id") private User customer;
    @Column(nullable=false) private Integer rating;
    private String title;
    @Column(columnDefinition="TEXT") private String comment;
    @Column(nullable=false) private String status="PUBLISHED";
}
