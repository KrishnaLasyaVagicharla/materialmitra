package com.materialmitra.dto;

import java.time.LocalDateTime;

import com.materialmitra.entity.Notification;

import lombok.Getter;

@Getter
public class NotificationResponse {

    private final Long id;
    private final String message;
    private final boolean read;
    private final LocalDateTime createdAt;

    public NotificationResponse(Notification n) {
        this.id = n.getId();
        this.message = n.getMessage();
        this.read = n.isReadFlag();
        this.createdAt = n.getCreatedAt();
    }
}