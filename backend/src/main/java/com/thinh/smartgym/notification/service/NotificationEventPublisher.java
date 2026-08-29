package com.thinh.smartgym.notification.service;

import com.thinh.smartgym.notification.entity.NotificationType;
import com.thinh.smartgym.notification.event.NotificationRequestedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
@RequiredArgsConstructor
public class NotificationEventPublisher {
    private final ApplicationEventPublisher publisher;

    public void publish(Long recipientId, NotificationType type, String title, String message,
                        String targetUrl, String deduplicationKey) {
        publisher.publishEvent(new NotificationRequestedEvent(recipientId, type, title, message,
                targetUrl, deduplicationKey));
    }

    public void publishAll(Collection<Long> recipientIds, NotificationType type, String title,
                           String message, String targetUrl, String deduplicationPrefix) {
        recipientIds.forEach(recipientId -> publish(recipientId, type, title, message, targetUrl,
                deduplicationPrefix + ":recipient:" + recipientId));
    }
}
