package com.thinh.smartgym.workout.log;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.BodyRegion;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.exercise.repository.ExerciseRepository;
import com.thinh.smartgym.membership.entity.MembershipPackage;
import com.thinh.smartgym.membership.repository.MembershipPackageRepository;
import com.thinh.smartgym.membership.subscription.entity.MemberSubscription;
import com.thinh.smartgym.membership.subscription.repository.MemberSubscriptionRepository;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.log.dto.WorkoutLogHistoryResponse;
import com.thinh.smartgym.workout.log.dto.WorkoutLogUpsertRequest;
import com.thinh.smartgym.workout.log.dto.WorkoutLogUpsertResult;
import com.thinh.smartgym.workout.log.entity.WorkoutLog;
import com.thinh.smartgym.workout.log.repository.WorkoutLogRepository;
import com.thinh.smartgym.workout.log.repository.WorkoutSessionRepository;
import com.thinh.smartgym.workout.log.service.WorkoutLogService;
import com.thinh.smartgym.progress.dto.ProgressAnalyticsResponse;
import com.thinh.smartgym.progress.service.ProgressAnalyticsService;
import com.thinh.smartgym.workout.plan.entity.WorkoutDay;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlanExercise;
import com.thinh.smartgym.workout.plan.repository.WorkoutPlanExerciseRepository;
import com.thinh.smartgym.workout.plan.repository.WorkoutPlanRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class WorkoutLogIntegrationTest {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @Autowired private WorkoutLogService service;
    @Autowired private ProgressAnalyticsService progressAnalyticsService;
    @Autowired private UserRepository userRepository;
    @Autowired private ExerciseRepository exerciseRepository;
    @Autowired private WorkoutPlanRepository planRepository;
    @Autowired private WorkoutPlanExerciseRepository detailRepository;
    @Autowired private MembershipPackageRepository packageRepository;
    @Autowired private MemberSubscriptionRepository subscriptionRepository;
    @Autowired private WorkoutLogRepository logRepository;
    @Autowired private WorkoutSessionRepository sessionRepository;
    @Autowired private Clock clock;

    @Test
    void createsUpdatesAndReadsHistoryAfterExerciseBecomesInactive() {
        User member = persistUser("log-member");
        User approver = persistUser("log-approver");
        activateSubscription(member, approver);
        Exercise exercise = exerciseRepository.saveAndFlush(new Exercise(
                "Integration Bench " + UUID.randomUUID(), "integration-bench-" + UUID.randomUUID(),
                MuscleGroup.CHEST, Set.of(), MovementPattern.PUSH, Set.of(BodyRegion.UPPER_BODY), Set.of(),
                DifficultyLevel.BEGINNER, Set.of(), "Instruction"));
        WorkoutPlan plan = activePlan(member, exercise);
        WorkoutPlanExercise detail = plan.getWorkoutDays().iterator().next().getPlanExercises().iterator().next();
        AuthenticatedUserPrincipal principal = principal(member);
        LocalDate today = LocalDate.now(clock.withZone(BUSINESS_ZONE));

        WorkoutLogUpsertResult created = service.upsert(principal,
                request(exercise.getId(), detail.getId(), today, 4, "20.0"));
        WorkoutLogUpsertResult updated = service.upsert(principal,
                request(exercise.getId(), detail.getId(), today, 5, "22.5"));

        assertThat(created.created()).isTrue();
        assertThat(updated.created()).isFalse();
        assertThat(logRepository.findHistory(member.getId(), today, today, exercise.getId(),
                PageRequest.of(0, 10)).getTotalElements()).isEqualTo(1);
        assertThat(sessionRepository.findForUpdate(member.getId(), today)).isPresent();
        assertThat(updated.response().actualSets()).isEqualTo(5);

        ProgressAnalyticsResponse analytics = progressAnalyticsService.getAnalytics(
                principal, today, today);
        assertThat(analytics.timeseries()).isEmpty();
        assertThat(analytics.workoutFrequencyByWeek()).singleElement().satisfies(week -> {
            assertThat(week.trainingDays()).isEqualTo(1);
            assertThat(week.weekStartDate()).isEqualTo(today.with(java.time.DayOfWeek.MONDAY));
        });
        assertThat(analytics.weightProgressByExercise()).singleElement()
                .extracting(value -> value.points().get(0).maxWeightUsedKg())
                .isEqualTo(new BigDecimal("22.5"));

        exercise.deactivate();
        exerciseRepository.saveAndFlush(exercise);
        WorkoutLogHistoryResponse history = service.exerciseHistory(principal, exercise.getId());
        assertThat(history.exerciseName()).isEqualTo(exercise.getName());
        assertThat(history.history()).hasSize(1);
    }

    @Test
    void memberCannotUseAnotherMembersActiveDetail() {
        User owner = persistUser("owner");
        User other = persistUser("other");
        User approver = persistUser("owner-approver");
        activateSubscription(owner, approver);
        activateSubscription(other, approver);
        Exercise exercise = exerciseRepository.saveAndFlush(new Exercise(
                "Ownership Bench " + UUID.randomUUID(), "ownership-bench-" + UUID.randomUUID(),
                MuscleGroup.CHEST, Set.of(), MovementPattern.PUSH, Set.of(BodyRegion.UPPER_BODY), Set.of(),
                DifficultyLevel.BEGINNER, Set.of(), "Instruction"));
        WorkoutPlan plan = activePlan(owner, exercise);
        WorkoutPlanExercise detail = plan.getWorkoutDays().iterator().next().getPlanExercises().iterator().next();
        LocalDate today = LocalDate.now(clock.withZone(BUSINESS_ZONE));

        assertThatThrownBy(() -> service.upsert(principal(other),
                request(exercise.getId(), detail.getId(), today, 4, "20.0")))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.CURRENT_WORKOUT_PLAN_NOT_FOUND));
    }

    @Test
    void futureDateIsRejectedWithValidationError() {
        User member = persistUser("future");
        User approver = persistUser("future-approver");
        activateSubscription(member, approver);
        Exercise exercise = exerciseRepository.saveAndFlush(new Exercise(
                "Future Bench " + UUID.randomUUID(), "future-bench-" + UUID.randomUUID(),
                MuscleGroup.CHEST, Set.of(), MovementPattern.PUSH, Set.of(BodyRegion.UPPER_BODY), Set.of(),
                DifficultyLevel.BEGINNER, Set.of(), "Instruction"));
        WorkoutPlan plan = activePlan(member, exercise);
        WorkoutPlanExercise detail = plan.getWorkoutDays().iterator().next().getPlanExercises().iterator().next();

        assertThatThrownBy(() -> service.upsert(principal(member),
                request(exercise.getId(), detail.getId(), LocalDate.now(clock.withZone(BUSINESS_ZONE)).plusDays(1), 4, "20.0")))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_ERROR));
    }

    private WorkoutLogUpsertRequest request(Long exerciseId, Long detailId, LocalDate date,
                                            int sets, String weight) {
        return new WorkoutLogUpsertRequest(exerciseId, detailId, date, sets, 10,
                new BigDecimal(weight), new BigDecimal("8.0"), null);
    }

    private WorkoutPlan activePlan(User member, Exercise exercise) {
        WorkoutPlan plan = new WorkoutPlan(member, "Integration Plan " + UUID.randomUUID(), "Full Body",
                FitnessGoal.BULK, "Integration", WorkoutPlanStatus.ACTIVE, WorkoutPlanSource.MANUAL, Instant.now());
        WorkoutDay day = new WorkoutDay(plan, 1, "Day 1", "Push");
        day.addPlanExercise(new WorkoutPlanExercise(day, exercise, 1, 3, 8,
                new BigDecimal("8.0"), 90, null));
        plan.addWorkoutDay(day);
        return planRepository.saveAndFlush(plan);
    }

    private void activateSubscription(User member, User approver) {
        MembershipPackage membershipPackage = packageRepository.saveAndFlush(new MembershipPackage(
                "Integration Package " + UUID.randomUUID(), "integration-package-" + UUID.randomUUID(),
                "Integration", (byte) 1, new BigDecimal("500000.00")));
        LocalDate today = LocalDate.now(clock.withZone(BUSINESS_ZONE));
        MemberSubscription subscription = new MemberSubscription(member, membershipPackage);
        subscription.approve(approver, Instant.now(clock), today.minusDays(1));
        subscriptionRepository.saveAndFlush(subscription);
    }

    private User persistUser(String prefix) {
        return userRepository.saveAndFlush(new User("Log " + prefix,
                "workout-log-" + prefix + "-" + UUID.randomUUID() + "@test.local",
                "hash", AccountStatus.ACTIVE));
    }

    private AuthenticatedUserPrincipal principal(User member) {
        User principalUser = new User(member.getFullName(), member.getEmail(), "hash", AccountStatus.ACTIVE);
        principalUser.setId(member.getId());
        Role role = new Role(RoleName.ROLE_MEMBER);
        role.setId(2L);
        principalUser.attachUserRole(new UserRole(principalUser, role));
        return AuthenticatedUserPrincipal.from(principalUser);
    }
}
