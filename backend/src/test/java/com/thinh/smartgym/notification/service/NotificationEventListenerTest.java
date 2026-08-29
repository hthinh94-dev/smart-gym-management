package com.thinh.smartgym.notification.service;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.notification.entity.Notification;
import com.thinh.smartgym.notification.entity.NotificationType;
import com.thinh.smartgym.notification.event.NotificationRequestedEvent;
import com.thinh.smartgym.notification.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationEventListenerTest {
    @Mock NotificationRepository notificationRepository;
    @Mock UserRepository userRepository;

    @Test
    void handle_sanitizesPlainTextAndPersistsAllowedInternalRoute() {
        User recipient = new User("Member", "member@test.local", "hash", AccountStatus.ACTIVE);
        recipient.setId(2L);
        when(userRepository.findById(2L)).thenReturn(Optional.of(recipient));
        NotificationEventListener listener = new NotificationEventListener(notificationRepository, userRepository);

        listener.handle(new NotificationRequestedEvent(2L, NotificationType.SUBSCRIPTION_APPROVED,
                "<b>Đã duyệt</b>", "<script>x</script> Gói tập đã được duyệt.",
                "/member/subscription", "approved:2"));

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getTitle()).doesNotContain("<");
        assertThat(captor.getValue().getMessage()).doesNotContain("<");
    }

    @Test
    void handle_ignoresDuplicateAndExternalRoute() {
        NotificationEventListener listener = new NotificationEventListener(notificationRepository, userRepository);
        when(notificationRepository.existsByDeduplicationKey("duplicate")).thenReturn(true);
        listener.handle(new NotificationRequestedEvent(2L, NotificationType.SUBSCRIPTION_APPROVED,
                "Title", "Message", "/member/subscription", "duplicate"));
        listener.handle(new NotificationRequestedEvent(2L, NotificationType.SUBSCRIPTION_APPROVED,
                "Title", "Message", "https://evil.example", "external"));
        verify(notificationRepository, never()).saveAndFlush(any());
    }
}
