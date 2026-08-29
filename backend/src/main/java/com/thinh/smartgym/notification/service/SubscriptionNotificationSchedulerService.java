package com.thinh.smartgym.notification.service;

import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.membership.assignment.repository.PtMemberAssignmentRepository;
import com.thinh.smartgym.membership.subscription.entity.MemberSubscription;
import com.thinh.smartgym.membership.subscription.entity.SubscriptionStatus;
import com.thinh.smartgym.membership.subscription.repository.MemberSubscriptionRepository;
import com.thinh.smartgym.notification.entity.NotificationType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubscriptionNotificationSchedulerService {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final List<Long> REMINDER_DAYS = List.of(30L, 5L, 1L);

    private final MemberSubscriptionRepository subscriptionRepository;
    private final PtMemberAssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final NotificationEventPublisher notificationPublisher;
    private final Clock clock;

    @Transactional(readOnly = true)
    public int publishDueNotifications() {
        LocalDate today = LocalDate.now(clock.withZone(BUSINESS_ZONE));
        List<Long> adminIds = userRepository.findActiveUserIdsByRole(RoleName.ROLE_ADMIN);
        int publishedEvents = 0;
        for (MemberSubscription subscription : subscriptionRepository
                .findAllByStatusOrderByCreatedAtDesc(SubscriptionStatus.ACTIVE)) {
            if (subscription.getEndDate() == null || subscription.getStartDate() == null
                    || today.isBefore(subscription.getStartDate())) continue;
            long days = ChronoUnit.DAYS.between(today, subscription.getEndDate());
            if (!REMINDER_DAYS.contains(days) && days > 0) continue;

            boolean expired = days <= 0;
            NotificationType type = expired ? NotificationType.SUBSCRIPTION_EXPIRED
                    : NotificationType.SUBSCRIPTION_EXPIRING;
            String milestone = expired ? "expired" : Long.toString(days);
            String title = expired ? "Gói tập đã hết hạn" : "Gói tập sắp hết hạn";
            String memberMessage = expired
                    ? "Gói " + subscription.getPackageNameSnapshot() + " của bạn đã hết hạn."
                    : "Gói " + subscription.getPackageNameSnapshot() + " còn " + days + " ngày.";
            String prefix = "subscription:" + subscription.getId() + ":" + type + ":" + milestone;

            notificationPublisher.publish(subscription.getMember().getId(), type, title, memberMessage,
                    "/member/subscription", prefix + ":recipient:" + subscription.getMember().getId());
            publishedEvents++;
            notificationPublisher.publishAll(adminIds, type, title,
                    "Gói tập của " + subscription.getMember().getFullName()
                            + (expired ? " đã hết hạn." : " còn " + days + " ngày."),
                    "/admin/subscriptions/expiring", prefix);
            publishedEvents += adminIds.size();

            var assignments = assignmentRepository.findAllByMemberIdAndActiveTrue(subscription.getMember().getId());
            for (var assignment : assignments) {
                notificationPublisher.publish(assignment.getPt().getId(), type, title,
                        memberMessage, "/pt/subscriptions/expiring",
                        prefix + ":recipient:" + assignment.getPt().getId());
                publishedEvents++;
            }
        }
        return publishedEvents;
    }
}
