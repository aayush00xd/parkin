package com.parkingmanagement.notification;

import java.time.Instant;

public record RealtimeEvent(String type,String subject,Object payload,Instant occurredAt) {}
