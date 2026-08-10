package com.thinh.smartgym.membership.subscription.scheduler;

import com.thinh.smartgym.membership.subscription.service.SubscriptionExpirationService;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class SubscriptionExpirationSchedulerTest {
    @Test
    void scheduledRun_ShouldDelegateOnceWithoutChangingUsers() {
        SubscriptionExpirationService service = mock(SubscriptionExpirationService.class);
        when(service.expireEndedSubscriptions()).thenReturn(2);
        new SubscriptionExpirationScheduler(service).synchronizeExpiredSubscriptions();
        verify(service).expireEndedSubscriptions();
    }
}
