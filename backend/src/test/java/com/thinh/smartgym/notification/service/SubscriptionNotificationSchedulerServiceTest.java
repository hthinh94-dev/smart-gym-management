package com.thinh.smartgym.notification.service;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.membership.assignment.repository.PtMemberAssignmentRepository;
import com.thinh.smartgym.membership.subscription.entity.MemberSubscription;
import com.thinh.smartgym.membership.subscription.entity.SubscriptionStatus;
import com.thinh.smartgym.membership.subscription.repository.MemberSubscriptionRepository;
import com.thinh.smartgym.notification.entity.NotificationType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionNotificationSchedulerServiceTest {
    @Mock MemberSubscriptionRepository subscriptionRepository;
    @Mock PtMemberAssignmentRepository assignmentRepository;
    @Mock UserRepository userRepository;
    @Mock NotificationEventPublisher publisher;

    @Test
    void publishesThirtyFiveOneAndExpiredMilestonesOnly() {
        LocalDate today = LocalDate.of(2026, 8, 29);
        User member = new User("Member", "member@test.local", "hash", AccountStatus.ACTIVE);
        member.setId(10L);
        List<MemberSubscription> subscriptions = List.of(
                subscription(1L, member, today.plusDays(30)),
                subscription(2L, member, today.plusDays(5)),
                subscription(3L, member, today.plusDays(1)),
                subscription(4L, member, today),
                subscription(5L, member, today.plusDays(12)));
        when(subscriptionRepository.findAllByStatusOrderByCreatedAtDesc(SubscriptionStatus.ACTIVE))
                .thenReturn(subscriptions);
        when(userRepository.findActiveUserIdsByRole(RoleName.ROLE_ADMIN)).thenReturn(List.of(99L));
        when(assignmentRepository.findAllByMemberIdAndActiveTrue(10L)).thenReturn(List.of());
        var service = new SubscriptionNotificationSchedulerService(subscriptionRepository,
                assignmentRepository, userRepository, publisher,
                Clock.fixed(Instant.parse("2026-08-29T04:00:00Z"), ZoneOffset.UTC));

        assertThat(service.publishDueNotifications()).isEqualTo(8);
        verify(publisher, times(3)).publish(eq(10L), eq(NotificationType.SUBSCRIPTION_EXPIRING),
                anyString(), anyString(), eq("/member/subscription"), anyString());
        verify(publisher).publish(eq(10L), eq(NotificationType.SUBSCRIPTION_EXPIRED),
                anyString(), anyString(), eq("/member/subscription"), anyString());
        verify(publisher, times(4)).publishAll(eq(List.of(99L)), any(), anyString(), anyString(),
                eq("/admin/subscriptions/expiring"), anyString());
    }

    private MemberSubscription subscription(Long id, User member, LocalDate endDate) {
        MemberSubscription subscription = mock(MemberSubscription.class);
        lenient().when(subscription.getId()).thenReturn(id);
        lenient().when(subscription.getMember()).thenReturn(member);
        lenient().when(subscription.getPackageNameSnapshot()).thenReturn("Gói Local");
        when(subscription.getStartDate()).thenReturn(LocalDate.of(2026, 8, 1));
        when(subscription.getEndDate()).thenReturn(endDate);
        return subscription;
    }
}
