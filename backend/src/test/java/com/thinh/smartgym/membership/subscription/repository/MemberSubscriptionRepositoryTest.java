package com.thinh.smartgym.membership.subscription.repository;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.membership.entity.MembershipPackage;
import com.thinh.smartgym.membership.repository.MembershipPackageRepository;
import com.thinh.smartgym.membership.subscription.entity.MemberSubscription;
import com.thinh.smartgym.membership.subscription.entity.SubscriptionStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class MemberSubscriptionRepositoryTest {

    @Autowired
    private MemberSubscriptionRepository memberSubscriptionRepository;

    @Autowired
    private MembershipPackageRepository membershipPackageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    @Transactional
    @DisplayName("Current query dung bien endDate exclusive va ownership member")
    void currentQuery_ShouldUseExclusiveEndDateAndMemberOwnership() {
        User owner = saveMember("owner");
        User other = saveMember("other");
        MembershipPackage membershipPackage = savePackage();
        MemberSubscription active = saveActive(owner, membershipPackage,
                LocalDate.of(2026, 8, 1), LocalDate.of(2026, 9, 1));

        assertThat(memberSubscriptionRepository.findCurrentByMemberId(
                owner.getId(), LocalDate.of(2026, 8, 31)))
                .contains(active);
        assertThat(memberSubscriptionRepository.findCurrentByMemberId(
                owner.getId(), LocalDate.of(2026, 9, 1)))
                .isEmpty();
        assertThat(memberSubscriptionRepository.findCurrentByMemberId(
                other.getId(), LocalDate.of(2026, 8, 31)))
                .isEmpty();
        assertThat(memberSubscriptionRepository.findByIdAndMemberId(active.getId(), other.getId()))
                .isEmpty();
    }

    @Test
    @DisplayName("Hai transaction dong thoi chi tao duoc mot PENDING")
    void uniqueConstraint_ShouldRejectConcurrentPendingRequests() throws Exception {
        TransactionTemplate transaction = requiresNewTransaction();
        Long[] ids = new Long[2];
        transaction.executeWithoutResult(status -> {
            ids[0] = saveMember("race").getId();
            ids[1] = savePackage().getId();
        });

        AtomicInteger successes = new AtomicInteger();
        AtomicInteger conflicts = new AtomicInteger();
        CountDownLatch start = new CountDownLatch(1);
        var executor = Executors.newFixedThreadPool(2);
        try {
            var task = (java.util.concurrent.Callable<Void>) () -> {
                start.await(5, TimeUnit.SECONDS);
                try {
                    transaction.executeWithoutResult(status -> {
                        User member = userRepository.findById(ids[0]).orElseThrow();
                        MembershipPackage membershipPackage = membershipPackageRepository
                                .findById(ids[1]).orElseThrow();
                        memberSubscriptionRepository.saveAndFlush(
                                new MemberSubscription(member, membershipPackage)
                        );
                    });
                    successes.incrementAndGet();
                } catch (DataIntegrityViolationException exception) {
                    conflicts.incrementAndGet();
                }
                return null;
            };
            var first = executor.submit(task);
            var second = executor.submit(task);
            start.countDown();
            first.get(15, TimeUnit.SECONDS);
            second.get(15, TimeUnit.SECONDS);

            assertThat(successes).hasValue(1);
            assertThat(conflicts).hasValue(1);
            assertThat(memberSubscriptionRepository.findByMemberIdAndStatus(
                    ids[0], SubscriptionStatus.PENDING)).isPresent();
        } finally {
            executor.shutdownNow();
            transaction.executeWithoutResult(status -> {
                memberSubscriptionRepository.findByMemberIdAndStatus(ids[0], SubscriptionStatus.PENDING)
                        .ifPresent(memberSubscriptionRepository::delete);
                memberSubscriptionRepository.flush();
                membershipPackageRepository.deleteById(ids[1]);
                userRepository.deleteById(ids[0]);
            });
        }
    }

    @Test
    @DisplayName("Hai transaction hủy đồng thời chỉ một transaction thay đổi trạng thái")
    void cancelPendingConcurrently_ShouldAllowOnlyOneStateTransition() throws Exception {
        TransactionTemplate transaction = requiresNewTransaction();
        Long[] ids = new Long[4];
        transaction.executeWithoutResult(status -> {
            ids[0] = saveMember("cancel-race-member").getId();
            ids[1] = saveMember("cancel-race-admin").getId();
            ids[2] = savePackage().getId();
            User member = userRepository.findById(ids[0]).orElseThrow();
            MembershipPackage membershipPackage = membershipPackageRepository.findById(ids[2]).orElseThrow();
            ids[3] = memberSubscriptionRepository
                    .saveAndFlush(new MemberSubscription(member, membershipPackage)).getId();
        });

        AtomicInteger successes = new AtomicInteger();
        AtomicInteger conflicts = new AtomicInteger();
        CountDownLatch start = new CountDownLatch(1);
        var executor = Executors.newFixedThreadPool(2);
        try {
            var task = (java.util.concurrent.Callable<Void>) () -> {
                start.await(5, TimeUnit.SECONDS);
                transaction.executeWithoutResult(status -> {
                    MemberSubscription subscription = memberSubscriptionRepository
                            .findByIdForUpdate(ids[3]).orElseThrow();
                    if (subscription.getStatus() == SubscriptionStatus.CANCELLED) {
                        conflicts.incrementAndGet();
                        return;
                    }
                    User actor = userRepository.findById(ids[1]).orElseThrow();
                    subscription.cancel(actor, Instant.parse("2026-08-11T07:00:00Z"));
                    memberSubscriptionRepository.saveAndFlush(subscription);
                    successes.incrementAndGet();
                });
                return null;
            };
            var first = executor.submit(task);
            var second = executor.submit(task);
            start.countDown();
            first.get(15, TimeUnit.SECONDS);
            second.get(15, TimeUnit.SECONDS);

            assertThat(successes).hasValue(1);
            assertThat(conflicts).hasValue(1);
            assertThat(memberSubscriptionRepository.findById(ids[3]))
                    .get().extracting(MemberSubscription::getStatus)
                    .isEqualTo(SubscriptionStatus.CANCELLED);
        } finally {
            executor.shutdownNow();
            deleteCancellationFixture(transaction, ids);
        }
    }

    @Test
    @DisplayName("Hủy subscription rollback trong database khi transaction thất bại")
    void cancelPending_WhenTransactionFails_ShouldRollbackDatabaseState() {
        TransactionTemplate transaction = requiresNewTransaction();
        Long[] ids = new Long[4];
        transaction.executeWithoutResult(status -> {
            ids[0] = saveMember("cancel-rollback-member").getId();
            ids[1] = saveMember("cancel-rollback-admin").getId();
            ids[2] = savePackage().getId();
            User member = userRepository.findById(ids[0]).orElseThrow();
            MembershipPackage membershipPackage = membershipPackageRepository.findById(ids[2]).orElseThrow();
            ids[3] = memberSubscriptionRepository
                    .saveAndFlush(new MemberSubscription(member, membershipPackage)).getId();
        });

        try {
            assertThatThrownBy(() -> transaction.executeWithoutResult(status -> {
                MemberSubscription subscription = memberSubscriptionRepository
                        .findByIdForUpdate(ids[3]).orElseThrow();
                User actor = userRepository.findById(ids[1]).orElseThrow();
                subscription.cancel(actor, Instant.parse("2026-08-11T07:00:00Z"));
                memberSubscriptionRepository.saveAndFlush(subscription);
                throw new IllegalStateException("force rollback after cancellation flush");
            })).isInstanceOf(IllegalStateException.class);

            transaction.executeWithoutResult(status -> {
                MemberSubscription persisted = memberSubscriptionRepository.findById(ids[3]).orElseThrow();
                assertThat(persisted.getStatus()).isEqualTo(SubscriptionStatus.PENDING);
                assertThat(persisted.getCancelledAt()).isNull();
                assertThat(persisted.getCancelledBy()).isNull();
            });
        } finally {
            deleteCancellationFixture(transaction, ids);
        }
    }

    @Test
    @DisplayName("Subscription CANCELLED không chặn yêu cầu PENDING mới")
    void cancelledSubscription_ShouldAllowNewPendingRequest() {
        User member = saveMember("cancelled-retry-member");
        User actor = saveMember("cancelled-retry-admin");
        MembershipPackage membershipPackage = savePackage();
        MemberSubscription cancelled = new MemberSubscription(member, membershipPackage);
        cancelled.cancel(actor, Instant.parse("2026-08-11T07:00:00Z"));
        memberSubscriptionRepository.saveAndFlush(cancelled);

        MemberSubscription nextRequest = memberSubscriptionRepository
                .saveAndFlush(new MemberSubscription(member, membershipPackage));

        assertThat(nextRequest.getStatus()).isEqualTo(SubscriptionStatus.PENDING);
        memberSubscriptionRepository.delete(nextRequest);
        memberSubscriptionRepository.delete(cancelled);
        memberSubscriptionRepository.flush();
        membershipPackageRepository.delete(membershipPackage);
        userRepository.deleteById(member.getId());
        userRepository.deleteById(actor.getId());
    }

    private TransactionTemplate requiresNewTransaction() {
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return transaction;
    }

    private void deleteCancellationFixture(TransactionTemplate transaction, Long[] ids) {
        transaction.executeWithoutResult(status -> {
            if (ids[3] != null) memberSubscriptionRepository.deleteById(ids[3]);
            memberSubscriptionRepository.flush();
            if (ids[2] != null) membershipPackageRepository.deleteById(ids[2]);
            if (ids[0] != null) userRepository.deleteById(ids[0]);
            if (ids[1] != null) userRepository.deleteById(ids[1]);
        });
    }

    private User saveMember(String prefix) {
        User user = new User(
                "Subscription Member",
                prefix + "." + UUID.randomUUID() + "@smartgym.test",
                "password-hash",
                AccountStatus.ACTIVE
        );
        return userRepository.saveAndFlush(user);
    }

    private MembershipPackage savePackage() {
        String suffix = UUID.randomUUID().toString();
        return membershipPackageRepository.saveAndFlush(new MembershipPackage(
                "Package " + suffix,
                "package " + suffix,
                null,
                (short) 30,
                new BigDecimal("500000.00")
        ));
    }

    private MemberSubscription saveActive(
            User member,
            MembershipPackage membershipPackage,
            LocalDate startDate,
            LocalDate endDate
    ) {
        MemberSubscription subscription = new MemberSubscription(member, membershipPackage);
        ReflectionTestUtils.setField(subscription, "status", SubscriptionStatus.ACTIVE);
        ReflectionTestUtils.setField(subscription, "startDate", startDate);
        ReflectionTestUtils.setField(subscription, "endDate", endDate);
        ReflectionTestUtils.setField(subscription, "approvedAt", Instant.parse("2026-08-01T00:00:00Z"));
        return memberSubscriptionRepository.saveAndFlush(subscription);
    }
}
