package com.thinh.smartgym.notification.event;

import com.thinh.smartgym.notification.entity.NotificationType;

public record NotificationRequestedEvent(
        Long recipientUserId,
        NotificationType type,
        String title,
        String message,
        String targetUrl,
        String deduplicationKey
) {
}
