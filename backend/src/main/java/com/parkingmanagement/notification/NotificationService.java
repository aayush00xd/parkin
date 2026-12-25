package com.parkingmanagement.notification;

import com.parkingmanagement.auth.CurrentUserService;
import java.time.Instant;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    private final ApplicationEventPublisher events;
    private final RealtimePublisher realtime;
    private final CurrentUserService currentUsers;

    public NotificationService(NotificationRepository notifications,ApplicationEventPublisher events,RealtimePublisher realtime,CurrentUserService currentUsers){this.notifications=notifications;this.events=events;this.realtime=realtime;this.currentUsers=currentUsers;}

    public Notification create(NotificationRequested request){
        var notification=new Notification();notification.setUser(request.user());notification.setChannel(request.channel());notification.setNotificationType(request.type());notification.setTitle(request.title());notification.setMessage(request.message());notifications.save(notification);events.publishEvent(request);realtime.publish("notifications","NOTIFICATION_CREATED",notificationSummary(notification));return notification;
    }

    @Async
    @Transactional
    public void process(NotificationRequested request){
        notifications.findAll().stream().filter(n->n.getUser()!=null&&request.user()!=null&&n.getUser().getId().equals(request.user().getId())&&n.getTitle().equals(request.title())&&n.getStatus().equals("PENDING")).findFirst().ifPresent(notification->{notification.setStatus("SENT");notification.setSentAt(Instant.now());notifications.save(notification);});
    }

    public List<Notification> myNotifications(Authentication authentication){return notifications.findByUserIdOrderByIdDesc(currentUsers.get(authentication).getId());}

    private record NotificationSummary(Long id,String channel,String type,String title,String message,String status){}
    private NotificationSummary notificationSummary(Notification n){return new NotificationSummary(n.getId(),n.getChannel(),n.getNotificationType(),n.getTitle(),n.getMessage(),n.getStatus());}
}
