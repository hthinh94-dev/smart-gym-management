package com.thinh.smartgym.workout.plan.service;

import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.exercise.repository.ExerciseRepository;
import com.thinh.smartgym.membership.subscription.guard.SubscriptionGuard;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.log.repository.WorkoutLogRepository;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanExerciseUpdateRequest;
import com.thinh.smartgym.workout.plan.entity.WorkoutDay;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlanExercise;
import com.thinh.smartgym.workout.plan.repository.WorkoutPlanExerciseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkoutPlanExerciseUpdateServiceTest {
    @Mock private WorkoutPlanExerciseRepository detailRepository;
    @Mock private WorkoutLogRepository logRepository;
    @Mock private ExerciseRepository exerciseRepository;
    @Mock private AccountStatusGuard accountStatusGuard;
    @Mock private SubscriptionGuard subscriptionGuard;
    private WorkoutPlanExerciseUpdateService service;
    private AuthenticatedUserPrincipal principal;

    @BeforeEach
    void setUp() {
        service = new WorkoutPlanExerciseUpdateService(detailRepository, logRepository,
                exerciseRepository, accountStatusGuard, subscriptionGuard,
                Clock.fixed(Instant.parse("2026-08-31T10:00:00Z"), ZoneOffset.UTC));
        principal = AuthenticatedUserPrincipal.from(member());
    }

    @Test
    void updatesOwnedDraftWithoutCreatingPlanChildren() {
        WorkoutPlanExercise detail = detail(WorkoutPlanStatus.DRAFT);
        Exercise replacement = exercise(2L, "Goblet Squat");
        when(detailRepository.findEditableOwnedDetailForUpdate(10L, 20L, 42L)).thenReturn(Optional.of(detail));
        when(exerciseRepository.findByIdAndActiveTrue(2L)).thenReturn(Optional.of(replacement));

        var result = service.update(principal, 10L, 20L,
                new WorkoutPlanExerciseUpdateRequest(2L, 4, 12, new BigDecimal("8.0"), 120, "Controlled tempo"));

        assertThat(result.exercise().exerciseId()).isEqualTo(2L);
        assertThat(result.exercise().plannedSets()).isEqualTo(4);
        assertThat(result.exercise().restSeconds()).isEqualTo(120);
        verify(detailRepository).flush();
    }

    @Test
    void protectsActiveDetailWithWorkoutHistory() {
        WorkoutPlanExercise detail = detail(WorkoutPlanStatus.ACTIVE);
        when(detailRepository.findEditableOwnedDetailForUpdate(10L, 20L, 42L)).thenReturn(Optional.of(detail));
        when(logRepository.existsByWorkoutPlanExercise_Id(20L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(principal, 10L, 20L,
                new WorkoutPlanExerciseUpdateRequest(2L, 4, 12, new BigDecimal("8.0"), 120, null)))
                .isInstanceOfSatisfying(BusinessException.class, error -> {
                    assertThat(error.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_ERROR);
                    assertThat(((java.util.Map<?, ?>) error.getDetails()).get("historyProtected")).isEqualTo(true);
                });
        verify(exerciseRepository, never()).findByIdAndActiveTrue(any());
        verify(detailRepository, never()).flush();
    }

    @Test
    void ownerScopeAndGuardsAreRequired() {
        when(detailRepository.findEditableOwnedDetailForUpdate(99L, 20L, 42L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update(principal, 99L, 20L,
                new WorkoutPlanExerciseUpdateRequest(2L, 4, 12, new BigDecimal("8.0"), 120, null)))
                .isInstanceOfSatisfying(BusinessException.class, error ->
                        assertThat(error.getErrorCode()).isEqualTo(ErrorCode.CURRENT_WORKOUT_PLAN_NOT_FOUND));
        verify(accountStatusGuard).validateAccountStatusByUserId(42L);
        verify(subscriptionGuard).requireActiveSubscription(42L);
    }

    private WorkoutPlanExercise detail(WorkoutPlanStatus status) {
        WorkoutPlan plan = new WorkoutPlan(member(), "Plan", "Full Body", FitnessGoal.BULK,
                "Plan", status, WorkoutPlanSource.AI_GENERATED, null);
        ReflectionTestUtils.setField(plan, "id", 10L);
        WorkoutDay day = new WorkoutDay(plan, 1, "Upper", "Push");
        WorkoutPlanExercise detail = new WorkoutPlanExercise(day, exercise(1L, "Bench Press"),
                1, 3, 10, new BigDecimal("7.0"), 90, null);
        ReflectionTestUtils.setField(detail, "id", 20L);
        day.addPlanExercise(detail);
        plan.addWorkoutDay(day);
        return detail;
    }

    private Exercise exercise(Long id, String name) {
        Exercise exercise = new Exercise(name, name.toLowerCase().replace(' ', '-'), MuscleGroup.CHEST,
                Set.of(), MovementPattern.PUSH, Set.of(com.thinh.smartgym.common.enums.BodyRegion.UPPER_BODY),
                Set.of(), DifficultyLevel.BEGINNER, Set.of(), "Instruction");
        ReflectionTestUtils.setField(exercise, "id", id);
        return exercise;
    }

    private User member() {
        User user = new User("Member", "member@test.local", "hash", AccountStatus.ACTIVE);
        user.setId(42L);
        Role role = new Role(RoleName.ROLE_MEMBER);
        role.setId(2L);
        user.attachUserRole(new UserRole(user, role));
        return user;
    }
}
