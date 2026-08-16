package com.thinh.smartgym.workout.plan.service;

import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.membership.subscription.guard.SubscriptionGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanActivationResponse;
import com.thinh.smartgym.workout.plan.entity.WorkoutDay;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlanExercise;
import com.thinh.smartgym.workout.plan.repository.WorkoutPlanRepository;
import com.thinh.smartgym.workout.plan.repository.projection.WorkoutPlanLockSnapshot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class WorkoutPlanActivationServiceTest {

    private static final Instant NOW = Instant.parse("2026-08-16T03:00:00Z");

    @Mock
    private WorkoutPlanRepository workoutPlanRepository;

    @Mock
    private SubscriptionGuard subscriptionGuard;

    private WorkoutPlanActivationService service;
    private AuthenticatedUserPrincipal principal;
    private WorkoutPlan oldActive;
    private WorkoutPlan draft;

    @BeforeEach
    void setUp() {
        service = new WorkoutPlanActivationService(
                workoutPlanRepository,
                subscriptionGuard,
                Clock.fixed(NOW, ZoneOffset.UTC)
        );
        User member = member(42L);
        principal = AuthenticatedUserPrincipal.from(member);
        oldActive = plan(member, 100L, WorkoutPlanStatus.ACTIVE, 0L);
        draft = plan(member, 200L, WorkoutPlanStatus.DRAFT, 0L);
        addExercise(draft);
    }

    @Test
    void activateArchivesPreviousPlanAndReturnsActivationDetails() {
        prepareSnapshots();

        WorkoutPlanActivationResponse response = service.activate(principal, draft.getId());

        assertThat(oldActive.getStatus()).isEqualTo(WorkoutPlanStatus.ARCHIVED);
        assertThat(draft.getStatus()).isEqualTo(WorkoutPlanStatus.ACTIVE);
        assertThat(draft.getActivatedAt()).isEqualTo(NOW);
        assertThat(response.workoutPlanId()).isEqualTo(200L);
        assertThat(response.previousStatus()).isEqualTo(WorkoutPlanStatus.DRAFT);
        assertThat(response.status()).isEqualTo(WorkoutPlanStatus.ACTIVE);
        assertThat(response.archivedWorkoutPlanId()).isEqualTo(100L);
        assertThat(response.activatedAt()).isEqualTo(NOW);
        verify(subscriptionGuard).requireActiveSubscription(42L);
        verify(workoutPlanRepository, times(2)).flush();
    }

    @Test
    void activateDraftWithoutPreviousPlanIsSupported() {
        when(workoutPlanRepository.findLockSnapshotsByMemberId(42L))
                .thenReturn(List.of(snapshot(draft)));
        when(workoutPlanRepository.findAllByMemberIdForUpdate(42L)).thenReturn(List.of(draft));
        when(workoutPlanRepository.findDetailedByIdAndMemberId(200L, 42L)).thenReturn(Optional.of(draft));

        WorkoutPlanActivationResponse response = service.activate(principal, 200L);

        assertThat(response.archivedWorkoutPlanId()).isNull();
        assertThat(draft.getStatus()).isEqualTo(WorkoutPlanStatus.ACTIVE);
    }

    @Test
    void activationRejectsPlanNotOwnedByMemberWithWrk001() {
        when(workoutPlanRepository.findLockSnapshotsByMemberId(42L)).thenReturn(List.of(snapshot(draft)));

        assertThatThrownBy(() -> service.activate(principal, 999L))
                .isInstanceOfSatisfying(BusinessException.class, exception -> {
                    assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.CURRENT_WORKOUT_PLAN_NOT_FOUND);
                    assertThat(exception.getDetails()).isEqualTo(Map.of("workoutPlanId", 999L));
                });

        verify(subscriptionGuard, never()).requireActiveSubscription(any());
    }

    @Test
    void activationRejectsNonDraftWithVal001BeforeSubscriptionCheck() {
        WorkoutPlan activeTarget = plan(member(42L), 300L, WorkoutPlanStatus.ACTIVE, 0L);
        when(workoutPlanRepository.findLockSnapshotsByMemberId(42L)).thenReturn(List.of(snapshot(activeTarget)));

        assertThatThrownBy(() -> service.activate(principal, 300L))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_ERROR));
        verify(subscriptionGuard, never()).requireActiveSubscription(any());
    }

    @Test
    void subscriptionGuardFailureIsReturnedUnchanged() {
        when(workoutPlanRepository.findLockSnapshotsByMemberId(42L))
                .thenReturn(List.of(snapshot(oldActive), snapshot(draft)));
        doThrow(new BusinessException(ErrorCode.ACTIVE_SUBSCRIPTION_REQUIRED))
                .when(subscriptionGuard).requireActiveSubscription(42L);

        assertThatThrownBy(() -> service.activate(principal, 200L))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.ACTIVE_SUBSCRIPTION_REQUIRED));
        assertThat(oldActive.getStatus()).isEqualTo(WorkoutPlanStatus.ACTIVE);
        assertThat(draft.getStatus()).isEqualTo(WorkoutPlanStatus.DRAFT);
        verify(workoutPlanRepository, never()).findAllByMemberIdForUpdate(any());
    }

    @Test
    void emptyPlanIsRejectedWithVal001() {
        WorkoutPlan empty = plan(member(42L), 201L, WorkoutPlanStatus.DRAFT, 0L);
        when(workoutPlanRepository.findLockSnapshotsByMemberId(42L)).thenReturn(List.of(snapshot(empty)));
        when(workoutPlanRepository.findAllByMemberIdForUpdate(42L)).thenReturn(List.of(empty));
        when(workoutPlanRepository.findDetailedByIdAndMemberId(201L, 42L)).thenReturn(Optional.of(empty));

        assertThatThrownBy(() -> service.activate(principal, 201L))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_ERROR));
    }

    @Test
    void dayWithoutExerciseIsRejectedWithVal001() {
        WorkoutPlan incomplete = plan(member(42L), 202L, WorkoutPlanStatus.DRAFT, 0L);
        incomplete.addWorkoutDay(new WorkoutDay(incomplete, 1, "Upper", "Push"));
        when(workoutPlanRepository.findLockSnapshotsByMemberId(42L)).thenReturn(List.of(snapshot(incomplete)));
        when(workoutPlanRepository.findAllByMemberIdForUpdate(42L)).thenReturn(List.of(incomplete));
        when(workoutPlanRepository.findDetailedByIdAndMemberId(202L, 42L)).thenReturn(Optional.of(incomplete));

        assertThatThrownBy(() -> service.activate(principal, 202L))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_ERROR));
    }

    @Test
    void staleSnapshotIsMappedToConcurrentUpdate() {
        when(workoutPlanRepository.findLockSnapshotsByMemberId(42L))
                .thenReturn(List.of(snapshot(oldActive), snapshot(draft)));
        WorkoutPlan changedDraft = plan(member(42L), 200L, WorkoutPlanStatus.ACTIVE, 1L);
        when(workoutPlanRepository.findAllByMemberIdForUpdate(42L)).thenReturn(List.of(oldActive, changedDraft));

        assertThatThrownBy(() -> service.activate(principal, 200L))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.CONCURRENT_UPDATE));
        verify(workoutPlanRepository, never()).findDetailedByIdAndMemberId(any(), any());
    }

    @Test
    void flushFailureIsMappedToConcurrentUpdateAndLeavesNoSuccessfulResponse() {
        prepareSnapshots();
        doNothing().doThrow(new org.springframework.dao.DataIntegrityViolationException("concurrent activation"))
                .when(workoutPlanRepository).flush();

        assertThatThrownBy(() -> service.activate(principal, 200L))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.CONCURRENT_UPDATE));
        assertThat(WorkoutPlanActivationService.class.getDeclaredMethods())
                .filteredOn(method -> method.getName().equals("activate"))
                .allSatisfy(method -> assertThat(method.isAnnotationPresent(Transactional.class)).isTrue());
    }

    private void prepareSnapshots() {
        when(workoutPlanRepository.findLockSnapshotsByMemberId(42L))
                .thenReturn(List.of(snapshot(oldActive), snapshot(draft)));
        when(workoutPlanRepository.findAllByMemberIdForUpdate(42L)).thenReturn(List.of(oldActive, draft));
        when(workoutPlanRepository.findDetailedByIdAndMemberId(200L, 42L)).thenReturn(Optional.of(draft));
    }

    private WorkoutPlanLockSnapshot snapshot(WorkoutPlan plan) {
        return new WorkoutPlanLockSnapshot(plan.getId(), plan.getStatus(), plan.getVersion());
    }

    private WorkoutPlan plan(User member, Long id, WorkoutPlanStatus status, Long version) {
        WorkoutPlan plan = new WorkoutPlan(member, "Plan " + id, "Full Body", FitnessGoal.BULK,
                "Plan explanation", status, WorkoutPlanSource.MANUAL,
                status == WorkoutPlanStatus.ACTIVE ? NOW.minusSeconds(60) : null);
        ReflectionTestUtils.setField(plan, "id", id);
        ReflectionTestUtils.setField(plan, "version", version);
        return plan;
    }

    private void addExercise(WorkoutPlan plan) {
        WorkoutDay day = new WorkoutDay(plan, 1, "Upper", "Push");
        plan.addWorkoutDay(day);
        Exercise exercise = new Exercise("Bench Press", "bench-press-" + plan.getId(),
                com.thinh.smartgym.common.enums.MuscleGroup.CHEST,
                Set.of(), com.thinh.smartgym.common.enums.MovementPattern.PUSH,
                Set.of(com.thinh.smartgym.common.enums.BodyRegion.UPPER_BODY), Set.of(),
                com.thinh.smartgym.common.enums.DifficultyLevel.BEGINNER, Set.of(), "Press.");
        ReflectionTestUtils.setField(exercise, "id", 500L);
        day.addPlanExercise(new WorkoutPlanExercise(day, exercise, 1, 3, 8,
                new BigDecimal("8.0"), 90, null));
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
