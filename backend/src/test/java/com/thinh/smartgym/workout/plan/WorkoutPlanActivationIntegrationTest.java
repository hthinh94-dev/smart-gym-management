package com.thinh.smartgym.workout.plan;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.BodyRegion;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.exercise.repository.ExerciseRepository;
import com.thinh.smartgym.membership.entity.MembershipPackage;
import com.thinh.smartgym.membership.repository.MembershipPackageRepository;
import com.thinh.smartgym.membership.subscription.entity.MemberSubscription;
import com.thinh.smartgym.membership.subscription.guard.SubscriptionGuard;
import com.thinh.smartgym.membership.subscription.repository.MemberSubscriptionRepository;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanActivationResponse;
import com.thinh.smartgym.workout.plan.entity.WorkoutDay;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlanExercise;
import com.thinh.smartgym.workout.plan.repository.WorkoutPlanRepository;
import com.thinh.smartgym.workout.plan.service.WorkoutPlanActivationService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class WorkoutPlanActivationIntegrationTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-08-16T03:00:00Z");
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @Autowired
    private WorkoutPlanActivationService activationService;

    @Autowired
    private WorkoutPlanRepository workoutPlanRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExerciseRepository exerciseRepository;

    @Autowired
    private MembershipPackageRepository packageRepository;

    @Autowired
    private MemberSubscriptionRepository subscriptionRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private SubscriptionGuard subscriptionGuard;

    @Autowired
    private Clock applicationClock;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private final CoordinatingClock coordinatingClock = new CoordinatingClock();

    @BeforeEach
    void useDeterministicClock() {
        ReflectionTestUtils.setField(activationService, "clock", coordinatingClock);
        ReflectionTestUtils.setField(subscriptionGuard, "clock", coordinatingClock);
    }

    @AfterEach
    void restoreApplicationClock() {
        ReflectionTestUtils.setField(activationService, "clock", applicationClock);
        ReflectionTestUtils.setField(subscriptionGuard, "clock", applicationClock);
    }

    static class CoordinatingClock extends Clock {

        private final AtomicReference<CyclicBarrier> readBarrier = new AtomicReference<>();

        void coordinateNextTwoReads() {
            readBarrier.set(new CyclicBarrier(2));
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            CyclicBarrier barrier = readBarrier.get();
            if (barrier != null) {
                try {
                    barrier.await(10, TimeUnit.SECONDS);
                    readBarrier.compareAndSet(barrier, null);
                } catch (Exception exception) {
                    throw new IllegalStateException("Concurrent activation test barrier failed", exception);
                }
            }
            return FIXED_INSTANT;
        }
    }

    @Test
    void activationArchivesOldPlanAndPersistsExactlyOneActivePlan() {
        User member = persistUser("activation");
        activateSubscription(member);
        WorkoutPlan oldActive = persistPlan(member, "Old Active", WorkoutPlanStatus.ACTIVE, false);
        WorkoutPlan draft = persistPlan(member, "New Draft", WorkoutPlanStatus.DRAFT, true);

        WorkoutPlanActivationResponse response = activationService.activate(principal(member), draft.getId());

        entityManager.clear();
        WorkoutPlan reloadedOld = workoutPlanRepository.findById(oldActive.getId()).orElseThrow();
        WorkoutPlan reloadedDraft = workoutPlanRepository.findById(draft.getId()).orElseThrow();
        assertThat(response.archivedWorkoutPlanId()).isEqualTo(oldActive.getId());
        assertThat(reloadedOld.getStatus()).isEqualTo(WorkoutPlanStatus.ARCHIVED);
        assertThat(reloadedDraft.getStatus()).isEqualTo(WorkoutPlanStatus.ACTIVE);
        assertThat(reloadedDraft.getActivatedAt()).isEqualTo(FIXED_INSTANT);
        assertThat(workoutPlanRepository.countByMemberIdAndStatus(member.getId(), WorkoutPlanStatus.ACTIVE))
                .isEqualTo(1);
    }

    @Test
    void activationRejectsExpiredSubscriptionBeforeChangingPlans() {
        User member = persistUser("expired");
        persistSubscription(member, LocalDate.now(BUSINESS_ZONE).minusMonths(2));
        WorkoutPlan draft = persistPlan(member, "Expired Draft", WorkoutPlanStatus.DRAFT, true);

        assertThatThrownBy(() -> activationService.activate(principal(member), draft.getId()))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.ACTIVE_SUBSCRIPTION_REQUIRED));

        entityManager.clear();
        assertThat(workoutPlanRepository.findById(draft.getId()).orElseThrow().getStatus())
                .isEqualTo(WorkoutPlanStatus.DRAFT);
    }

    @Test
    void activationRejectsNotStartedSubscriptionBeforeChangingPlans() {
        User member = persistUser("not-started");
        persistSubscription(member, LocalDate.now(BUSINESS_ZONE).plusDays(1));
        WorkoutPlan draft = persistPlan(member, "Future Draft", WorkoutPlanStatus.DRAFT, true);

        assertThatThrownBy(() -> activationService.activate(principal(member), draft.getId()))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.ACTIVE_SUBSCRIPTION_REQUIRED));

        entityManager.clear();
        assertThat(workoutPlanRepository.findById(draft.getId()).orElseThrow().getStatus())
                .isEqualTo(WorkoutPlanStatus.DRAFT);
    }

    @Test
    void activationRejectsPlanOwnedByAnotherMember() {
        User owner = persistUser("owner");
        User otherMember = persistUser("other");
        activateSubscription(owner);
        WorkoutPlan otherDraft = persistPlan(otherMember, "Other Draft", WorkoutPlanStatus.DRAFT, true);

        assertThatThrownBy(() -> activationService.activate(principal(owner), otherDraft.getId()))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.CURRENT_WORKOUT_PLAN_NOT_FOUND));
    }

    @Test
    void activationRollsBackArchiveAndActivateWhenOuterTransactionFails() {
        User member = persistUser("rollback");
        activateSubscription(member);
        WorkoutPlan oldActive = persistPlan(member, "Rollback Active", WorkoutPlanStatus.ACTIVE, false);
        WorkoutPlan draft = persistPlan(member, "Rollback Draft", WorkoutPlanStatus.DRAFT, true);
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);

        assertThatThrownBy(() -> transaction.executeWithoutResult(status -> {
            activationService.activate(principal(member), draft.getId());
            throw new IllegalStateException("Simulated downstream failure");
        })).isInstanceOf(IllegalStateException.class);

        entityManager.clear();
        assertThat(workoutPlanRepository.findById(oldActive.getId()).orElseThrow().getStatus())
                .isEqualTo(WorkoutPlanStatus.ACTIVE);
        assertThat(workoutPlanRepository.findById(draft.getId()).orElseThrow().getStatus())
                .isEqualTo(WorkoutPlanStatus.DRAFT);
        assertThat(workoutPlanRepository.countByMemberIdAndStatus(member.getId(), WorkoutPlanStatus.ACTIVE))
                .isEqualTo(1);
    }

    @Test
    void concurrentActivationAllowsOneWinnerAndReturnsCon001ForTheOtherRequest() throws Exception {
        User member = persistUser("concurrent");
        activateSubscription(member);
        persistPlan(member, "Concurrent Active", WorkoutPlanStatus.ACTIVE, false);
        WorkoutPlan firstDraft = persistPlan(member, "Concurrent Draft A", WorkoutPlanStatus.DRAFT, true);
        WorkoutPlan secondDraft = persistPlan(member, "Concurrent Draft B", WorkoutPlanStatus.DRAFT, true);
        AuthenticatedUserPrincipal principal = principal(member);
        coordinatingClock.coordinateNextTwoReads();

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<String> first = executor.submit(() -> activateConcurrently(
                    principal, firstDraft.getId(), ready, start));
            Future<String> second = executor.submit(() -> activateConcurrently(
                    principal, secondDraft.getId(), ready, start));
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();

            assertThat(List.of(first.get(15, TimeUnit.SECONDS), second.get(15, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder("SUCCESS", ErrorCode.CONCURRENT_UPDATE.getCode());
        }

        entityManager.clear();
        assertThat(workoutPlanRepository.countByMemberIdAndStatus(member.getId(), WorkoutPlanStatus.ACTIVE))
                .isEqualTo(1);
        assertThat(workoutPlanRepository.countByMemberIdAndStatus(member.getId(), WorkoutPlanStatus.DRAFT))
                .isEqualTo(1);
    }

    private String activateConcurrently(
            AuthenticatedUserPrincipal principal,
            Long workoutPlanId,
            CountDownLatch ready,
            CountDownLatch start
    ) throws InterruptedException {
        ready.countDown();
        if (!start.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Concurrent activation start timed out");
        }
        try {
            activationService.activate(principal, workoutPlanId);
            return "SUCCESS";
        } catch (BusinessException exception) {
            return exception.getErrorCode().getCode();
        }
    }

    private User persistUser(String prefix) {
        return userRepository.saveAndFlush(new User(
                "Workout Member " + prefix,
                "workout-activation-" + prefix + "-" + UUID.randomUUID() + "@test.local",
                "hash",
                AccountStatus.ACTIVE
        ));
    }

    private AuthenticatedUserPrincipal principal(User member) {
        User principalUser = new User(member.getFullName(), member.getEmail(), "hash", AccountStatus.ACTIVE);
        principalUser.setId(member.getId());
        com.thinh.smartgym.auth.entity.Role role = new com.thinh.smartgym.auth.entity.Role(
                com.thinh.smartgym.common.enums.RoleName.ROLE_MEMBER);
        principalUser.attachUserRole(new com.thinh.smartgym.auth.entity.UserRole(principalUser, role));
        return AuthenticatedUserPrincipal.from(principalUser);
    }

    private WorkoutPlan persistPlan(User member, String name, WorkoutPlanStatus status, boolean complete) {
        Exercise exercise = exerciseRepository.saveAndFlush(new Exercise(
                "Activation Exercise " + UUID.randomUUID(),
                "activation-exercise-" + UUID.randomUUID(),
                MuscleGroup.CHEST, Set.of(), MovementPattern.PUSH,
                Set.of(BodyRegion.UPPER_BODY), Set.of(), DifficultyLevel.BEGINNER,
                Set.of(), "Perform with control."
        ));
        WorkoutPlan plan = new WorkoutPlan(member, name, "Full Body", FitnessGoal.BULK,
                "Activation test", status, WorkoutPlanSource.MANUAL,
                status == WorkoutPlanStatus.ACTIVE ? FIXED_INSTANT.minusSeconds(60) : null);
        if (complete) {
            WorkoutDay day = new WorkoutDay(plan, 1, "Upper", "Push");
            plan.addWorkoutDay(day);
            day.addPlanExercise(new WorkoutPlanExercise(day, exercise, 1, 3, 8,
                    new BigDecimal("8.0"), 90, null));
        }
        return workoutPlanRepository.saveAndFlush(plan);
    }

    private void activateSubscription(User member) {
        LocalDate today = LocalDate.now(Clock.systemUTC().withZone(BUSINESS_ZONE));
        persistSubscription(member, today.minusDays(1));
    }

    private void persistSubscription(User member, LocalDate startDate) {
        String suffix = UUID.randomUUID().toString();
        MembershipPackage membershipPackage = packageRepository.saveAndFlush(new MembershipPackage(
                "Activation Package " + suffix,
                "activation-package-" + suffix,
                "Integration package",
                (byte) 1,
                new BigDecimal("500000.00")
        ));
        User approver = persistUser("approver");
        MemberSubscription subscription = new MemberSubscription(member, membershipPackage);
        subscription.approve(approver, FIXED_INSTANT, startDate);
        subscriptionRepository.saveAndFlush(subscription);
        assertThat(subscription.getEndDate())
                .isEqualTo(startDate.plusMonths(subscription.getPackageDurationMonthsSnapshot()));
    }
}
