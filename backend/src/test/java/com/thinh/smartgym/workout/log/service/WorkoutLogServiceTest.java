package com.thinh.smartgym.workout.log.service;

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
import com.thinh.smartgym.common.response.PageResponse;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.exercise.repository.ExerciseRepository;
import com.thinh.smartgym.membership.subscription.guard.SubscriptionGuard;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.log.dto.WorkoutLogHistoryResponse;
import com.thinh.smartgym.workout.log.dto.WorkoutLogResponse;
import com.thinh.smartgym.workout.log.dto.WorkoutLogUpsertRequest;
import com.thinh.smartgym.workout.log.dto.WorkoutLogUpsertResult;
import com.thinh.smartgym.workout.log.entity.WorkoutLog;
import com.thinh.smartgym.workout.log.entity.WorkoutSession;
import com.thinh.smartgym.workout.log.repository.WorkoutLogRepository;
import com.thinh.smartgym.workout.log.repository.WorkoutSessionRepository;
import com.thinh.smartgym.workout.plan.entity.WorkoutDay;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlanExercise;
import com.thinh.smartgym.workout.plan.repository.WorkoutPlanExerciseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkoutLogServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 8, 21);

    @Mock private WorkoutLogRepository logRepository;
    @Mock private WorkoutSessionRepository sessionRepository;
    @Mock private WorkoutPlanExerciseRepository detailRepository;
    @Mock private ExerciseRepository exerciseRepository;
    @Mock private AccountStatusGuard accountStatusGuard;
    @Mock private SubscriptionGuard subscriptionGuard;

    private WorkoutLogService service;
    private AuthenticatedUserPrincipal principal;
    private WorkoutPlanExercise detail;
    private Exercise exercise;
    private WorkoutSession session;

    @BeforeEach
    void setUp() {
        service = new WorkoutLogService(logRepository, sessionRepository, detailRepository,
                exerciseRepository, accountStatusGuard, subscriptionGuard,
                Clock.fixed(Instant.parse("2026-08-20T17:00:00Z"), ZoneOffset.UTC));
        User member = member(42L);
        principal = AuthenticatedUserPrincipal.from(member);
        WorkoutPlan plan = new WorkoutPlan(member, "M6", "Full body", FitnessGoal.BULK,
                "Progress", WorkoutPlanStatus.ACTIVE, WorkoutPlanSource.MANUAL, Instant.now());
        WorkoutDay day = new WorkoutDay(plan, 1, "Day 1", "Full body");
        exercise = exercise(12L, "Bench Press", false);
        detail = new WorkoutPlanExercise(day, exercise, 1, 4, 10,
                new BigDecimal("8.0"), 90, null);
        session = new WorkoutSession(member, day, TODAY);
        lenient().when(detailRepository.findActiveOwnedDetail(1055L, 42L)).thenReturn(Optional.of(detail));
    }

    @Test
    void createsLogForOwnedActiveDetailAndUsesSubscriptionGuard() {
        when(logRepository.findByMemberDateExercise(42L, TODAY, 12L)).thenReturn(Optional.empty());
        when(sessionRepository.findForUpdate(42L, TODAY)).thenReturn(Optional.of(session));
        when(logRepository.saveAndFlush(any(WorkoutLog.class))).thenAnswer(invocation -> {
            WorkoutLog log = invocation.getArgument(0);
            ReflectionTestUtils.setField(log, "id", 8801L);
            return log;
        });

        WorkoutLogUpsertResult result = service.upsert(principal, request(TODAY, 4, 10,
                "22.5", "8.0"));

        assertThat(result.created()).isTrue();
        assertThat(result.response().logId()).isEqualTo(8801L);
        assertThat(result.response().memberId()).isEqualTo(42L);
        verify(accountStatusGuard).validateAccountStatusByUserId(42L);
        verify(subscriptionGuard).requireActiveSubscription(42L);
    }

    @Test
    void updatesExistingLogInPlaceForSameMemberDateExercise() {
        WorkoutLog existing = new WorkoutLog(session, member(42L), TODAY, detail, exercise,
                3, 8, new BigDecimal("7.0"), new BigDecimal("20.0"), "old");
        ReflectionTestUtils.setField(existing, "id", 8801L);
        when(logRepository.findByMemberDateExercise(42L, TODAY, 12L)).thenReturn(Optional.of(existing));
        when(logRepository.saveAndFlush(existing)).thenReturn(existing);

        WorkoutLogUpsertResult result = service.upsert(principal, request(TODAY, 5, 9,
                "25.0", "9.0"));

        assertThat(result.created()).isFalse();
        assertThat(result.response().actualSets()).isEqualTo(5);
        assertThat(result.response().actualReps()).isEqualTo(9);
        assertThat(result.response().weightUsedKg()).isEqualByComparingTo("25.0");
        verify(sessionRepository, never()).findForUpdate(any(), any());
    }

    @Test
    void rejectsFutureDateBeforeWriting() {
        assertThatThrownBy(() -> service.upsert(principal, request(TODAY.plusDays(1), 4, 10,
                "22.5", "8.0")))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_ERROR));
        verify(detailRepository, never()).findActiveOwnedDetail(any(), any());
        verify(logRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsExerciseMismatchWithPlanDetail() {
        WorkoutLogUpsertRequest request = new WorkoutLogUpsertRequest(31L, 1055L, TODAY,
                4, 10, new BigDecimal("22.5"), new BigDecimal("8.0"), null);
        assertThatThrownBy(() -> service.upsert(principal, request))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_ERROR));
        verify(logRepository, never()).saveAndFlush(any());
    }

    @Test
    void historyIsAvailableWithoutSubscriptionAndKeepsInactiveExerciseName() {
        Exercise inactive = exercise(12L, "Old Bench Press", true);
        when(exerciseRepository.findById(12L)).thenReturn(Optional.of(inactive));
        when(logRepository.findExerciseHistory(42L, 12L)).thenReturn(List.of());

        WorkoutLogHistoryResponse response = service.exerciseHistory(principal, 12L);

        assertThat(response.exerciseName()).isEqualTo("Old Bench Press");
        assertThat(response.history()).isEmpty();
        verify(subscriptionGuard, never()).requireActiveSubscription(any());
    }

    @Test
    void pagedHistoryUsesPrincipalMemberAndDateFilters() {
        when(logRepository.findHistory(any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        PageResponse<WorkoutLogResponse> response = service.history(principal, 0, 20,
                TODAY.minusDays(10), TODAY, null);

        assertThat(response.currentPage()).isZero();
        verify(logRepository).findHistory(eq(42L), eq(TODAY.minusDays(10)), eq(TODAY), isNull(), any());
        verify(subscriptionGuard, never()).requireActiveSubscription(any());
    }

    @Test
    void pagedHistoryPassesExerciseFilterWithoutChangingOwnerScope() {
        when(logRepository.findHistory(any(), any(), any(), any(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        service.history(principal, 0, 20, null, null, 12L);

        verify(logRepository).findHistory(eq(42L), isNull(), isNull(), eq(12L), any());
    }

    private WorkoutLogUpsertRequest request(LocalDate date, int sets, int reps, String weight, String rpe) {
        return new WorkoutLogUpsertRequest(12L, 1055L, date, sets, reps,
                new BigDecimal(weight), new BigDecimal(rpe), null);
    }

    private Exercise exercise(Long id, String name, boolean inactive) {
        Exercise value = new Exercise(name, name.toLowerCase().replace(' ', '-'), MuscleGroup.CHEST,
                Set.of(), MovementPattern.PUSH, Set.of(BodyRegion.UPPER_BODY), Set.of(),
                DifficultyLevel.BEGINNER, Set.of(), "Instruction");
        ReflectionTestUtils.setField(value, "id", id);
        if (inactive) value.deactivate();
        return value;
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
