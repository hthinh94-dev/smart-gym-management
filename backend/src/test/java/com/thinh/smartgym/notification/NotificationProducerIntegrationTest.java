package com.thinh.smartgym.notification;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.notification.entity.NotificationType;
import com.thinh.smartgym.notification.repository.NotificationRepository;
import com.thinh.smartgym.notification.service.NotificationEventPublisher;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class NotificationProducerIntegrationTest {
    @Autowired NotificationEventPublisher publisher;
    @Autowired NotificationRepository notificationRepository;
    @Autowired UserRepository userRepository;
    @Autowired PlatformTransactionManager transactionManager;

    private String committedKey;
    private String rolledBackKey;
    private Long recipientId;

    @AfterEach
    void cleanUp() {
        if (committedKey != null) notificationRepository.findByDeduplicationKey(committedKey)
                .ifPresent(notificationRepository::delete);
        if (rolledBackKey != null) notificationRepository.findByDeduplicationKey(rolledBackKey)
                .ifPresent(notificationRepository::delete);
        if (recipientId != null) userRepository.deleteById(recipientId);
    }

    @Test
    void afterCommitPersistsOnceAndRollbackPersistsNothing() {
        User recipient = userRepository.saveAndFlush(new User("Notification Recipient",
                "notification-" + UUID.randomUUID() + "@smartgym.test", "hash", AccountStatus.ACTIVE));
        recipientId = recipient.getId();
        committedKey = "integration-commit:" + UUID.randomUUID();
        rolledBackKey = "integration-rollback:" + UUID.randomUUID();
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);

        transaction.executeWithoutResult(status -> publisher.publish(recipientId,
                NotificationType.SUBSCRIPTION_APPROVED, "Đã duyệt", "Gói tập đã được duyệt.",
                "/member/subscription", committedKey));
        transaction.executeWithoutResult(status -> publisher.publish(recipientId,
                NotificationType.SUBSCRIPTION_APPROVED, "Đã duyệt", "Gói tập đã được duyệt.",
                "/member/subscription", committedKey));
        transaction.executeWithoutResult(status -> {
            publisher.publish(recipientId, NotificationType.SUBSCRIPTION_CANCELLED,
                    "Đã hủy", "Gói tập đã bị hủy.", "/member/subscription", rolledBackKey);
            status.setRollbackOnly();
        });

        assertThat(notificationRepository.findByDeduplicationKey(committedKey)).isPresent();
        assertThat(notificationRepository.findByDeduplicationKey(rolledBackKey)).isEmpty();
        assertThat(notificationRepository.findAll().stream()
                .filter(item -> committedKey.equals(item.getDeduplicationKey()))).hasSize(1);
    }
}
