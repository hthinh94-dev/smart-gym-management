package com.thinh.smartgym.membership.subscription.scheduler;

import com.thinh.smartgym.membership.subscription.service.SubscriptionExpirationService;
import com.thinh.smartgym.notification.service.SubscriptionNotificationSchedulerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class SubscriptionExpirationScheduler {

    private final SubscriptionExpirationService expirationService;
    private final SubscriptionNotificationSchedulerService notificationSchedulerService;

    @Scheduled(cron = "${application.membership.subscription-expiration-cron:0 5 0 * * *}",
            zone = "Asia/Ho_Chi_Minh")
    public void synchronizeExpiredSubscriptions() {
        int notificationEvents = notificationSchedulerService.publishDueNotifications();
        int expiredCount = expirationService.expireEndedSubscriptions();
        log.info("Subscription expiration synchronization completed: notificationEvents={}, expiredCount={}",
                notificationEvents, expiredCount);
    }
}
