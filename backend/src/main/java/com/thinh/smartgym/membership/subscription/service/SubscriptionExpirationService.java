package com.thinh.smartgym.membership.subscription.service;

import com.thinh.smartgym.membership.subscription.repository.MemberSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class SubscriptionExpirationService {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final MemberSubscriptionRepository subscriptionRepository;
    private final Clock clock;

    @Transactional
    public int expireEndedSubscriptions() {
        LocalDate today = LocalDate.now(clock.withZone(BUSINESS_ZONE));
        return subscriptionRepository.expireActiveSubscriptionsEndingOnOrBefore(today);
    }
}
