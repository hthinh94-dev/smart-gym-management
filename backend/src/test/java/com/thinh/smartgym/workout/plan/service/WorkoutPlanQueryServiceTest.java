package com.thinh.smartgym.workout.plan.service;

import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.BodyRegion;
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
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanCurrentResponse;
import com.thinh.smartgym.workout.plan.entity.WorkoutDay;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlanExercise;
import com.thinh.smartgym.workout.plan.repository.WorkoutPlanRepository;
import com.thinh.smartgym.recommendation.repository.AiRecommendationRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkoutPlanQueryServiceTest {

    @Mock
    private WorkoutPlanRepository workoutPlanRepository;

    @Mock
    private AccountStatusGuard accountStatusGuard;

    @Mock
    private AiRecommendationRepository aiRecommendationRepository;

    private WorkoutPlanQueryService service;

    @BeforeEach
    void setUp() {
        service = new WorkoutPlanQueryService(workoutPlanRepository, accountStatusGuard,
                aiRecommendationRepository, new ObjectMapper());
    }

    @Test
    void currentPlanUsesPrincipalOwnershipAndSortsNestedData() {
        AuthenticatedUserPrincipal principal = principal(42L);
        WorkoutPlan plan = detailedPlan();
        when(workoutPlanRepository.findDetailedByMemberIdAndStatus(42L, WorkoutPlanStatus.ACTIVE))
                .thenReturn(Optional.of(plan));

        WorkoutPlanCurrentResponse response = service.getCurrentPlan(principal);

        verify(accountStatusGuard).validateAccountStatusByUserId(42L);
        verify(workoutPlanRepository).findDetailedByMemberIdAndStatus(42L, WorkoutPlanStatus.ACTIVE);
        assertThat(response.workoutPlanId()).isEqualTo(900L);
        assertThat(response.workoutSchedule()).extracting(day -> day.dayNumber()).containsExactly(1, 2);
        assertThat(response.workoutSchedule().getFirst().exercises())
                .extracting(exercise -> exercise.exerciseOrder()).containsExactly(1, 2);
        assertThat(response.workoutSchedule().getFirst().exercises().getFirst().exerciseName())
                .isEqualTo("Inactive Row");
    }

    @Test
    void noActivePlanReturnsWrk001() {
        AuthenticatedUserPrincipal principal = principal(42L);
        when(workoutPlanRepository.findDetailedByMemberIdAndStatus(42L, WorkoutPlanStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getCurrentPlan(principal))
                .isInstanceOfSatisfying(BusinessException.class, exception -> {
                    assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.CURRENT_WORKOUT_PLAN_NOT_FOUND);
                    assertThat(exception.getDetails()).isEqualTo(
                            java.util.Map.of("requiredPlanStatus", "ACTIVE"));
                });
    }

    private WorkoutPlan detailedPlan() {
        User member = member(42L);
        WorkoutPlan plan = new WorkoutPlan(member, "M4 Strength", "Upper/Lower", FitnessGoal.BULK,
                "Progressive overload", WorkoutPlanStatus.ACTIVE, WorkoutPlanSource.MANUAL,
                Instant.parse("2026-08-15T03:00:00Z"));
        ReflectionTestUtils.setField(plan, "id", 900L);

        WorkoutDay second = new WorkoutDay(plan, 2, "Lower", "Legs");
        WorkoutDay first = new WorkoutDay(plan, 1, "Upper", "Push and pull");
        plan.addWorkoutDay(second);
        plan.addWorkoutDay(first);

        Exercise later = exercise(2L, "Bench Press", false);
        Exercise earlier = exercise(1L, "Inactive Row", true);
        first.addPlanExercise(new WorkoutPlanExercise(first, later, 2, 3, 10,
                new BigDecimal("7.5"), 90, null));
        first.addPlanExercise(new WorkoutPlanExercise(first, earlier, 1, 4, 8,
                new BigDecimal("8.0"), 120, "Historical inactive exercise"));
        return plan;
    }

    private Exercise exercise(Long id, String name, boolean inactive) {
        Exercise exercise = new Exercise(name, name.toLowerCase().replace(' ', '-'), MuscleGroup.BACK,
                Set.of(), MovementPattern.PULL, Set.of(BodyRegion.UPPER_BODY), Set.of(),
                DifficultyLevel.BEGINNER, Set.of(), "Instruction");
        ReflectionTestUtils.setField(exercise, "id", id);
        if (inactive) exercise.deactivate();
        return exercise;
    }

    private AuthenticatedUserPrincipal principal(Long id) {
        return AuthenticatedUserPrincipal.from(member(id));
    }

    private User member(Long id) {
        User user = new User("Member", "member-" + id + "@test.local", "hash", AccountStatus.ACTIVE);
        user.setId(id);
        Role role = new Role(RoleName.ROLE_MEMBER);
        role.setId(2L);
        user.attachUserRole(new UserRole(user, role));
        return user;
    }
}
