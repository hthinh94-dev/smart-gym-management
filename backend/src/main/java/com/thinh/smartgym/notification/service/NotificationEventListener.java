package com.thinh.smartgym.notification.service;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.notification.entity.Notification;
import com.thinh.smartgym.notification.event.NotificationRequestedEvent;
import com.thinh.smartgym.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventListener {
    private static final Set<String> ALLOWED_ROUTES = Set.of(
            "/admin/subscriptions", "/admin/subscriptions/expiring",
            "/admin/pt-assignments", "/member", "/member/subscription",
            "/pt/subscriptions/expiring");

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handle(NotificationRequestedEvent event) {
        try {
            if (event.recipientUserId() == null || !ALLOWED_ROUTES.contains(event.targetUrl())
                    || event.deduplicationKey() == null || event.deduplicationKey().isBlank()
                    || notificationRepository.existsByDeduplicationKey(event.deduplicationKey())) return;
            User recipient = userRepository.findById(event.recipientUserId()).orElse(null);
            if (recipient == null) return;
            notificationRepository.saveAndFlush(new Notification(recipient, event.type(),
                    plainText(event.title()), plainText(event.message()), event.targetUrl(),
                    event.deduplicationKey()));
        } catch (DataIntegrityViolationException exception) {
            log.debug("Notification deduplicated: key={}", event.deduplicationKey());
        } catch (RuntimeException exception) {
            log.warn("Notification delivery failed: type={}, recipientId={}",
                    event.type(), event.recipientUserId());
        }
    }

    private String plainText(String value) {
        return value == null ? "" : value.replaceAll("<[^>]*>", "").trim();
    }
}
