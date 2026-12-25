package com.parkingmanagement.notification;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventListener {
    private final NotificationService service;
    public NotificationEventListener(NotificationService service){this.service=service;}

    @EventListener
    public void process(NotificationRequested request){service.process(request);}
}
