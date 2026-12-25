package com.parkingmanagement.notification;

import com.parkingmanagement.user.entity.User;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="notifications")
public class Notification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id") private User user;
    @Column(nullable=false) private String channel;
    @Column(name="notification_type",nullable=false) private String notificationType;
    @Column(nullable=false) private String title;
    @Column(nullable=false) private String message;
    @Column(nullable=false) private String status="PENDING";
    @Column(name="read_at") private Instant readAt;
    @Column(name="sent_at") private Instant sentAt;
}
