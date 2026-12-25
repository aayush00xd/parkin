package com.parkingmanagement.notification;

import com.parkingmanagement.user.entity.User;

public record NotificationRequested(User user,String channel,String type,String title,String message) {}
