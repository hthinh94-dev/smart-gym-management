package com.thinh.smartgym.membership.subscription.repository;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.membership.entity.MembershipPackage;
import com.thinh.smartgym.membership.repository.MembershipPackageRepository;
import com.thinh.smartgym.membership.subscription.entity.MemberSubscription;
import com.thinh.smartgym.membership.subscription.entity.RenewalRequestStatus;
import com.thinh.smartgym.membership.subscription.entity.SubscriptionRenewalRequest;
import com.thinh.smartgym.membership.subscription.entity.SubscriptionStatus;
import com.thinh.smartgym.membership.subscription.repository.MemberSubscriptionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class SubscriptionRenewalRequestRepositoryTest {
    @Autowired private SubscriptionRenewalRequestRepository renewalRepository;
    @Autowired private MemberSubscriptionRepository subscriptionRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private MembershipPackageRepository packageRepository;

    @Test
    @Transactional
    void renewalRequest_ShouldPersistSnapshotAndFindPendingBySubscription() {
        String suffix = UUID.randomUUID().toString();
        User member = userRepository.saveAndFlush(new User("Renewal Member", "renewal-" + suffix + "@test.local", "hash", AccountStatus.ACTIVE));
        MembershipPackage packageEntity = packageRepository.saveAndFlush(new MembershipPackage(
                "Renewal Package " + suffix, "renewal-" + suffix, null, (short) 30, new BigDecimal("300000")));
        MemberSubscription active = new MemberSubscription(member, packageEntity);
        org.springframework.test.util.ReflectionTestUtils.setField(active, "status", SubscriptionStatus.ACTIVE);
        org.springframework.test.util.ReflectionTestUtils.setField(active, "startDate", LocalDate.of(2026, 8, 1));
        org.springframework.test.util.ReflectionTestUtils.setField(active, "endDate", LocalDate.of(2026, 9, 1));
        org.springframework.test.util.ReflectionTestUtils.setField(active, "approvedAt", java.time.Instant.now());
        active = subscriptionRepository.saveAndFlush(active);
        SubscriptionRenewalRequest renewal = renewalRepository.saveAndFlush(
                new SubscriptionRenewalRequest(member, active, packageEntity));

        assertThat(renewalRepository.findByActiveSubscriptionIdAndStatus(active.getId(), RenewalRequestStatus.PENDING))
                .get().extracting(SubscriptionRenewalRequest::getPackageDurationDaysSnapshot).isEqualTo((short) 30);
        assertThat(renewalRepository.findByIdForUpdate(renewal.getId())).isPresent();
    }

    @Test
    @Transactional
    void uniqueConstraint_ShouldRejectTwoPendingRenewalsForOneActiveSubscription() {
        String suffix = UUID.randomUUID().toString();
        User member = userRepository.saveAndFlush(new User("Concurrent Renewal", "concurrent-" + suffix + "@test.local", "hash", AccountStatus.ACTIVE));
        MembershipPackage packageEntity = packageRepository.saveAndFlush(new MembershipPackage(
                "Concurrent Package " + suffix, "concurrent-" + suffix, null, (short) 30, new BigDecimal("300000")));
        MemberSubscription active = new MemberSubscription(member, packageEntity);
        org.springframework.test.util.ReflectionTestUtils.setField(active, "status", SubscriptionStatus.ACTIVE);
        org.springframework.test.util.ReflectionTestUtils.setField(active, "startDate", LocalDate.of(2026, 8, 1));
        org.springframework.test.util.ReflectionTestUtils.setField(active, "endDate", LocalDate.of(2026, 9, 1));
        org.springframework.test.util.ReflectionTestUtils.setField(active, "approvedBy", member);
        org.springframework.test.util.ReflectionTestUtils.setField(active, "approvedAt", java.time.Instant.now());
        active = subscriptionRepository.saveAndFlush(active);
        renewalRepository.saveAndFlush(new SubscriptionRenewalRequest(member, active, packageEntity));

        MemberSubscription lockedActive = active;
        assertThatThrownBy(() -> renewalRepository.saveAndFlush(
                new SubscriptionRenewalRequest(member, lockedActive, packageEntity)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
