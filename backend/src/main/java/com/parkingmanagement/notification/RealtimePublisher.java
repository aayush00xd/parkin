package com.parkingmanagement.notification;

import java.time.Instant;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class RealtimePublisher {
    private final SimpMessagingTemplate messaging;
    public RealtimePublisher(SimpMessagingTemplate messaging){this.messaging=messaging;}

    public void publish(String subject,String type,Object payload){
        messaging.convertAndSend("/topic/"+subject,new RealtimeEvent(type,subject,payload,Instant.now()));
    }
}
