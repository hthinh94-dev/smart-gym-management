package com.thinh.smartgym.membership.subscription.service;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.membership.entity.MembershipPackage;
import com.thinh.smartgym.membership.repository.MembershipPackageRepository;
import com.thinh.smartgym.membership.subscription.entity.MemberSubscription;
import com.thinh.smartgym.membership.subscription.entity.SubscriptionStatus;
import com.thinh.smartgym.membership.subscription.repository.MemberSubscriptionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SubscriptionExpirationServiceTest {

    @Autowired
    private MemberSubscriptionRepository subscriptionRepository;

    @Autowired
    private MembershipPackageRepository packageRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @Transactional
    void schedulerService_ShouldExpireEndedSubscriptionRemainIdempotentAndKeepUserActive() {
        String suffix = UUID.randomUUID().toString();
        LocalDate businessDate = LocalDate.of(2026, 8, 10);
        User member = userRepository.saveAndFlush(new User(
                "Expiration Member", "expiration-" + suffix + "@test.local", "hash", AccountStatus.ACTIVE));
        MembershipPackage membershipPackage = packageRepository.saveAndFlush(new MembershipPackage(
                "Expiration Package " + suffix, "expiration-package-" + suffix,
                null, (short) 30, new BigDecimal("300000")));
        MemberSubscription subscription = new MemberSubscription(member, membershipPackage);
        subscription.approve(member, Instant.parse("2026-07-11T01:00:00Z"), businessDate.minusMonths(1).minusDays(1));
        subscription = subscriptionRepository.saveAndFlush(subscription);

        SubscriptionExpirationService service = new SubscriptionExpirationService(
                subscriptionRepository,
                Clock.fixed(Instant.parse("2026-08-09T17:30:00Z"), ZoneOffset.UTC));

        int firstRun = service.expireEndedSubscriptions();
        int secondRun = service.expireEndedSubscriptions();

        assertThat(firstRun).isPositive();
        assertThat(secondRun).isZero();
        assertThat(subscriptionRepository.findById(subscription.getId()))
                .get().extracting(MemberSubscription::getStatus)
                .isEqualTo(SubscriptionStatus.EXPIRED);
        assertThat(userRepository.findById(member.getId()))
                .get().extracting(User::getAccountStatus)
                .isEqualTo(AccountStatus.ACTIVE);
    }
}
