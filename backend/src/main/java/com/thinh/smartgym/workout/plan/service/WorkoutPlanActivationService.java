package com.thinh.smartgym.workout.plan.service;

import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.membership.subscription.guard.SubscriptionGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanActivationResponse;
import com.thinh.smartgym.workout.plan.entity.WorkoutDay;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
import com.thinh.smartgym.workout.plan.repository.WorkoutPlanRepository;
import com.thinh.smartgym.workout.plan.repository.projection.WorkoutPlanLockSnapshot;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PessimisticLockException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class WorkoutPlanActivationService {

    private final WorkoutPlanRepository workoutPlanRepository;
    private final SubscriptionGuard subscriptionGuard;
    private final Clock clock;

    @Transactional
    public WorkoutPlanActivationResponse activate(
            AuthenticatedUserPrincipal principal,
            Long workoutPlanId
    ) {
        Long memberId = requireMemberId(principal);
        requirePlanId(workoutPlanId);

        List<WorkoutPlanLockSnapshot> snapshots = workoutPlanRepository.findLockSnapshotsByMemberId(memberId);
        WorkoutPlanLockSnapshot targetSnapshot = snapshots.stream()
                .filter(snapshot -> snapshot.id().equals(workoutPlanId))
                .findFirst()
                .orElseThrow(() -> planNotFound(workoutPlanId));
        requireDraft(targetSnapshot.status(), workoutPlanId);

        subscriptionGuard.requireActiveSubscription(memberId);

        try {
            List<WorkoutPlan> lockedPlans = workoutPlanRepository.findAllByMemberIdForUpdate(memberId);
            ensureAggregateUnchanged(snapshots, lockedPlans, workoutPlanId);

            WorkoutPlan target = workoutPlanRepository.findDetailedByIdAndMemberId(workoutPlanId, memberId)
                    .orElseThrow(() -> planNotFound(workoutPlanId));
            requireDraft(target.getStatus(), workoutPlanId);
            requireCompleteStructure(target);

            WorkoutPlan archivedPlan = lockedPlans.stream()
                    .filter(plan -> plan.getStatus() == WorkoutPlanStatus.ACTIVE)
                    .findFirst()
                    .orElse(null);
            if (archivedPlan != null) {
                archivedPlan.archive();
                workoutPlanRepository.flush();
            }

            Instant activatedAt = Instant.now(clock);
            target.activate(activatedAt);
            workoutPlanRepository.flush();

            return new WorkoutPlanActivationResponse(
                    target.getId(),
                    targetSnapshot.status(),
                    target.getStatus(),
                    archivedPlan == null ? null : archivedPlan.getId(),
                    activatedAt
            );
        } catch (ObjectOptimisticLockingFailureException | OptimisticLockException
                 | PessimisticLockingFailureException | PessimisticLockException
                 | DataIntegrityViolationException exception) {
            throw concurrentUpdate(workoutPlanId);
        }
    }

    private void ensureAggregateUnchanged(
            List<WorkoutPlanLockSnapshot> snapshots,
            List<WorkoutPlan> lockedPlans,
            Long workoutPlanId
    ) {
        Map<Long, WorkoutPlanLockSnapshot> expected = new LinkedHashMap<>();
        snapshots.forEach(snapshot -> expected.put(snapshot.id(), snapshot));
        if (expected.size() != lockedPlans.size()) {
            throw concurrentUpdate(workoutPlanId);
        }
        for (WorkoutPlan plan : lockedPlans) {
            WorkoutPlanLockSnapshot snapshot = expected.get(plan.getId());
            if (snapshot == null
                    || snapshot.status() != plan.getStatus()
                    || !Objects.equals(snapshot.version(), plan.getVersion())) {
                throw concurrentUpdate(workoutPlanId);
            }
        }
    }

    private void requireCompleteStructure(WorkoutPlan plan) {
        if (plan.getWorkoutDays().isEmpty()) {
            throw invalidStructure(plan.getId(), "workoutDays", "Workout Plan phải có ít nhất một ngày tập.");
        }
        List<Integer> emptyDays = plan.getWorkoutDays().stream()
                .filter(day -> day.getPlanExercises().isEmpty())
                .map(WorkoutDay::getDayNumber)
                .map(Byte::intValue)
                .sorted()
                .toList();
        if (!emptyDays.isEmpty()) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Mỗi ngày tập phải có ít nhất một bài tập trước khi kích hoạt giáo án.",
                    Map.of("workoutPlanId", plan.getId(), "field", "workoutSchedule", "emptyDayNumbers", emptyDays)
            );
        }
    }

    private void requireDraft(WorkoutPlanStatus status, Long workoutPlanId) {
        if (status != WorkoutPlanStatus.DRAFT) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Chỉ giáo án DRAFT mới có thể được kích hoạt.",
                    Map.of("workoutPlanId", workoutPlanId, "currentStatus", status.name(),
                            "requiredStatus", WorkoutPlanStatus.DRAFT.name())
            );
        }
    }

    private Long requireMemberId(AuthenticatedUserPrincipal principal) {
        if (principal == null || principal.getId() == null || principal.getId() <= 0) {
            throw new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR);
        }
        return principal.getId();
    }

    private void requirePlanId(Long workoutPlanId) {
        if (workoutPlanId == null || workoutPlanId <= 0) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    Map.of("field", "id", "constraint", "ID giáo án phải lớn hơn 0."));
        }
    }

    private BusinessException planNotFound(Long workoutPlanId) {
        return new BusinessException(
                ErrorCode.CURRENT_WORKOUT_PLAN_NOT_FOUND,
                "Không tìm thấy giáo án thuộc hội viên hiện tại.",
                Map.of("workoutPlanId", workoutPlanId)
        );
    }

    private BusinessException invalidStructure(Long workoutPlanId, String field, String message) {
        return new BusinessException(
                ErrorCode.VALIDATION_ERROR,
                message,
                Map.of("workoutPlanId", workoutPlanId, "field", field)
        );
    }

    private BusinessException concurrentUpdate(Long workoutPlanId) {
        return new BusinessException(
                ErrorCode.CONCURRENT_UPDATE,
                Map.of("workoutPlanId", workoutPlanId, "retryAfterReload", true)
        );
    }
}
