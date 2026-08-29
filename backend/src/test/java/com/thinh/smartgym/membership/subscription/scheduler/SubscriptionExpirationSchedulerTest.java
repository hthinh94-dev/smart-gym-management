package com.thinh.smartgym.membership.subscription.scheduler;

import com.thinh.smartgym.membership.subscription.service.SubscriptionExpirationService;
import com.thinh.smartgym.notification.service.SubscriptionNotificationSchedulerService;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class SubscriptionExpirationSchedulerTest {
    @Test
    void scheduledRun_ShouldDelegateOnceWithoutChangingUsers() {
        SubscriptionExpirationService service = mock(SubscriptionExpirationService.class);
        SubscriptionNotificationSchedulerService notificationService = mock(SubscriptionNotificationSchedulerService.class);
        when(service.expireEndedSubscriptions()).thenReturn(2);
        when(notificationService.publishDueNotifications()).thenReturn(4);
        new SubscriptionExpirationScheduler(service, notificationService).synchronizeExpiredSubscriptions();
        verify(notificationService).publishDueNotifications();
        verify(service).expireEndedSubscriptions();
    }
}
