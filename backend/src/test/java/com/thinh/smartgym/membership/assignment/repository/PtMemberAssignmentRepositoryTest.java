package com.thinh.smartgym.membership.assignment.repository;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.membership.assignment.entity.PtMemberAssignment;
import com.thinh.smartgym.membership.entity.MembershipPackage;
import com.thinh.smartgym.membership.repository.MembershipPackageRepository;
import com.thinh.smartgym.membership.subscription.entity.MemberSubscription;
import com.thinh.smartgym.membership.subscription.repository.MemberSubscriptionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PtMemberAssignmentRepositoryTest {
    @Autowired PtMemberAssignmentRepository repository;
    @Autowired UserRepository userRepository;
    @Autowired MembershipPackageRepository packageRepository;
    @Autowired MemberSubscriptionRepository subscriptionRepository;

    @Test
    @Transactional
    void assignment_ShouldPersistOwnershipAndSupportSoftUnassign() {
        String suffix = UUID.randomUUID().toString();
        User pt = userRepository.saveAndFlush(new User("PT", "pt-" + suffix + "@test.local", "hash", AccountStatus.ACTIVE));
        User member = userRepository.saveAndFlush(new User("Member", "member-" + suffix + "@test.local", "hash", AccountStatus.ACTIVE));
        PtMemberAssignment assignment = repository.saveAndFlush(
                new PtMemberAssignment(pt, member, Instant.parse("2026-08-10T01:00:00Z")));

        assertThat(repository.existsByPtIdAndMemberIdAndActiveTrue(pt.getId(), member.getId())).isTrue();
        assertThat(repository.findPairForUpdate(pt.getId(), member.getId())).contains(assignment);
        assignment.deactivate();
        repository.saveAndFlush(assignment);
        assertThat(repository.existsByPtIdAndMemberIdAndActiveTrue(pt.getId(), member.getId())).isFalse();
    }

    @Test
    @Transactional
    void expiryQueries_ShouldEnforceDayBoundariesAndPtOwnershipInDatabase() {
        String suffix = UUID.randomUUID().toString();
        LocalDate today = LocalDate.of(2026, 8, 10);
        User pt = saveUser("PT", "pt-boundary-" + suffix);
        User otherPt = saveUser("Other PT", "other-pt-" + suffix);
        User day1 = saveUser("Day 1", "day1-" + suffix);
        User day30 = saveUser("Day 30", "day30-" + suffix);
        User day31 = saveUser("Day 31", "day31-" + suffix);
        User day0 = saveUser("Day 0", "day0-" + suffix);
        MembershipPackage package30 = packageRepository.saveAndFlush(new MembershipPackage(
                "Boundary 30 " + suffix, "boundary-30-" + suffix, null, (short) 30, new BigDecimal("300000")));
        MembershipPackage package31 = packageRepository.saveAndFlush(new MembershipPackage(
                "Boundary 31 " + suffix, "boundary-31-" + suffix, null, (short) 60, new BigDecimal("310000")));
        MemberSubscription subscriptionDay1 = saveActive(day1, package30, pt, today.minusDays(30));
        MemberSubscription subscriptionDay30 = saveActive(day30, package30, pt, today.minusDays(1));
        MemberSubscription subscriptionDay31 = saveActive(day31, package31, pt, today);
        MemberSubscription subscriptionDay0 = saveActive(day0, package30, pt, today.minusDays(31));
        repository.saveAndFlush(new PtMemberAssignment(pt, day1, Instant.parse("2026-08-10T01:00:00Z")));
        repository.saveAndFlush(new PtMemberAssignment(otherPt, day30, Instant.parse("2026-08-10T01:00:00Z")));

        assertThat(subscriptionRepository.findExpiringForAdmin(today, 30))
                .extracting(item -> item.getSubscriptionId())
                .contains(subscriptionDay1.getId(), subscriptionDay30.getId())
                .doesNotContain(subscriptionDay31.getId(), subscriptionDay0.getId());
        assertThat(subscriptionRepository.findExpiringForPt(pt.getId(), today, 30))
                .extracting(item -> item.getMemberId()).containsExactly(day1.getId());
    }

    private User saveUser(String name, String emailPrefix) {
        return userRepository.saveAndFlush(new User(name, emailPrefix + "@test.local", "hash", AccountStatus.ACTIVE));
    }

    private MemberSubscription saveActive(User member, MembershipPackage membershipPackage, User approver, LocalDate startDate) {
        MemberSubscription subscription = new MemberSubscription(member, membershipPackage);
        subscription.approve(approver, Instant.parse("2026-08-01T01:00:00Z"), startDate);
        return subscriptionRepository.saveAndFlush(subscription);
    }
}
