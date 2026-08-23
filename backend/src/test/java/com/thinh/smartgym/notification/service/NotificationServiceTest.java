package com.thinh.smartgym.notification.service;

import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.notification.dto.NotificationResponse;
import com.thinh.smartgym.notification.entity.Notification;
import com.thinh.smartgym.notification.entity.NotificationType;
import com.thinh.smartgym.notification.repository.NotificationRepository;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock private NotificationRepository repository;
    @Mock private AccountStatusGuard accountStatusGuard;

    private NotificationService service;
    private AuthenticatedUserPrincipal principal;

    @BeforeEach
    void setUp() {
        service = new NotificationService(repository, accountStatusGuard,
                Clock.fixed(Instant.parse("2026-08-23T03:00:00Z"), ZoneOffset.UTC));
        principal = principal(101L);
    }

    @Test
    void listsOnlyPrincipalNotificationsWithUnreadFilterAndPageSize() {
        Notification notification = notification();
        when(repository.findByRecipient_IdAndReadAtIsNull(eq(101L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(notification)));

        var response = service.list(principal, 1, 10, true);

        assertThat(response.content()).hasSize(1);
        assertThat(response.content().getFirst().title()).isEqualTo("Gói tập được duyệt");
        verify(repository).findByRecipient_IdAndReadAtIsNull(eq(101L), any(Pageable.class));
        verify(accountStatusGuard).validateAccountStatusByUserId(101L);
    }

    @Test
    void unreadCountAndReadAllAreRecipientScoped() {
        when(repository.countByRecipient_IdAndReadAtIsNull(101L)).thenReturn(3L);
        when(repository.markAllRead(eq(101L), any(Instant.class))).thenReturn(3);

        assertThat(service.unreadCount(principal).unreadCount()).isEqualTo(3);
        assertThat(service.markAllRead(principal).updatedCount()).isEqualTo(3);
        verify(repository).countByRecipient_IdAndReadAtIsNull(101L);
        verify(repository).markAllRead(eq(101L), any(Instant.class));
    }

    @Test
    void wrongOwnerIsHiddenAsNotificationNotFound() {
        when(repository.findByIdAndRecipientIdForUpdate(5L, 101L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.markRead(principal, 5L))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode().getCode()).isEqualTo("NOT-001"));
    }

    private Notification notification() {
        User recipient = user(101L);
        Notification notification = new Notification(recipient, NotificationType.SUBSCRIPTION_APPROVED,
                "Gói tập được duyệt", "Yêu cầu của bạn đã được duyệt.", "/member/subscription", "demo-1");
        notification.setCreatedAt(Instant.parse("2026-08-22T10:00:00Z"));
        return notification;
    }

    private AuthenticatedUserPrincipal principal(Long id) {
        User user = user(id);
        Role role = new Role(RoleName.ROLE_MEMBER);
        role.setId(2L);
        user.attachUserRole(new UserRole(user, role));
        return AuthenticatedUserPrincipal.from(user);
    }

    private User user(Long id) {
        User user = new User("Notification Member", "notification-" + id + "@smartgym.test", "hash", AccountStatus.ACTIVE);
        user.setId(id);
        return user;
    }
}
