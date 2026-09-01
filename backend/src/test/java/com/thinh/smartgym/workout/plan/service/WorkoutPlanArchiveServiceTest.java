package com.thinh.smartgym.workout.plan.service;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
import com.thinh.smartgym.workout.plan.repository.WorkoutPlanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkoutPlanArchiveServiceTest {
    @Mock private WorkoutPlanRepository repository;
    @Mock private AccountStatusGuard accountStatusGuard;
    private WorkoutPlanArchiveService service;
    private AuthenticatedUserPrincipal principal;

    @BeforeEach
    void setUp() {
        service = new WorkoutPlanArchiveService(repository, accountStatusGuard,
                Clock.fixed(Instant.parse("2026-08-31T10:00:00Z"), ZoneOffset.UTC));
        principal = AuthenticatedUserPrincipal.from(member());
    }

    @Test
    void archivesOwnedActivePlanWithoutDeletingHistory() {
        WorkoutPlan plan = plan(200L, WorkoutPlanStatus.ACTIVE);
        when(repository.findByIdAndMemberIdForUpdate(200L, 42L)).thenReturn(Optional.of(plan));

        var response = service.archive(principal, 200L);

        assertThat(response.previousStatus()).isEqualTo(WorkoutPlanStatus.ACTIVE);
        assertThat(response.status()).isEqualTo(WorkoutPlanStatus.ARCHIVED);
        assertThat(plan.getStatus()).isEqualTo(WorkoutPlanStatus.ARCHIVED);
        verify(repository).flush();
        verify(repository, never()).delete(plan);
    }

    @Test
    void archivesDraftPlan() {
        WorkoutPlan plan = plan(201L, WorkoutPlanStatus.DRAFT);
        when(repository.findByIdAndMemberIdForUpdate(201L, 42L)).thenReturn(Optional.of(plan));
        assertThat(service.archive(principal, 201L).status()).isEqualTo(WorkoutPlanStatus.ARCHIVED);
    }

    @Test
    void rejectsOtherMembersPlanAndAlreadyArchivedPlan() {
        when(repository.findByIdAndMemberIdForUpdate(999L, 42L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.archive(principal, 999L))
                .isInstanceOfSatisfying(BusinessException.class, error ->
                        assertThat(error.getErrorCode()).isEqualTo(ErrorCode.CURRENT_WORKOUT_PLAN_NOT_FOUND));

        WorkoutPlan archived = plan(202L, WorkoutPlanStatus.ARCHIVED);
        when(repository.findByIdAndMemberIdForUpdate(202L, 42L)).thenReturn(Optional.of(archived));
        assertThatThrownBy(() -> service.archive(principal, 202L))
                .isInstanceOfSatisfying(BusinessException.class, error ->
                        assertThat(error.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_ERROR));
    }

    @Test
    void validatesAccountStatusBeforeRepositoryAccess() {
        assertThatThrownBy(() -> service.archive(principal, 203L))
                .isInstanceOf(BusinessException.class);
        verify(accountStatusGuard).validateAccountStatusByUserId(42L);
    }

    private WorkoutPlan plan(Long id, WorkoutPlanStatus status) {
        User member = member();
        WorkoutPlan plan = new WorkoutPlan(member, "Plan", "Full Body", FitnessGoal.BULK,
                "Safe plan", status, WorkoutPlanSource.AI_GENERATED,
                status == WorkoutPlanStatus.ACTIVE ? Instant.parse("2026-08-30T10:00:00Z") : null);
        ReflectionTestUtils.setField(plan, "id", id);
        return plan;
    }

    private User member() {
        User member = new User("Member", "member@test.local", "hash", AccountStatus.ACTIVE);
        member.setId(42L);
        com.thinh.smartgym.auth.entity.Role role = new com.thinh.smartgym.auth.entity.Role(
                com.thinh.smartgym.common.enums.RoleName.ROLE_MEMBER);
        role.setId(2L);
        member.attachUserRole(new com.thinh.smartgym.auth.entity.UserRole(member, role));
        return member;
    }
}
