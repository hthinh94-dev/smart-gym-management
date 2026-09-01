package com.thinh.smartgym.workout.plan.service;

import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.exercise.repository.ExerciseRepository;
import com.thinh.smartgym.membership.subscription.guard.SubscriptionGuard;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.log.repository.WorkoutLogRepository;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanExerciseResponse;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanExerciseUpdateRequest;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanExerciseUpdateResponse;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlanExercise;
import com.thinh.smartgym.workout.plan.repository.WorkoutPlanExerciseRepository;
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
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WorkoutPlanExerciseUpdateService {
    private final WorkoutPlanExerciseRepository detailRepository;
    private final WorkoutLogRepository logRepository;
    private final ExerciseRepository exerciseRepository;
    private final AccountStatusGuard accountStatusGuard;
    private final SubscriptionGuard subscriptionGuard;
    private final Clock clock;

    @Transactional
    public WorkoutPlanExerciseUpdateResponse update(AuthenticatedUserPrincipal principal,
                                                     Long planId, Long detailId,
                                                     WorkoutPlanExerciseUpdateRequest request) {
        Long memberId = requireMemberId(principal);
        if (planId == null || planId <= 0 || detailId == null || detailId <= 0) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    Map.of("field", "id", "constraint", "ID giáo án và detail phải lớn hơn 0."));
        }
        accountStatusGuard.validateAccountStatusByUserId(memberId);
        subscriptionGuard.requireActiveSubscription(memberId);
        try {
            WorkoutPlanExercise detail = detailRepository.findEditableOwnedDetailForUpdate(
                            planId, detailId, memberId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.CURRENT_WORKOUT_PLAN_NOT_FOUND,
                            "Không tìm thấy chi tiết giáo án thuộc hội viên hiện tại.",
                            Map.of("workoutPlanId", planId, "workoutPlanDetailId", detailId)));
            if (detail.getWorkoutDay().getWorkoutPlan().getStatus() == WorkoutPlanStatus.ACTIVE
                    && logRepository.existsByWorkoutPlanExercise_Id(detailId)) {
                throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                        "Không thể sửa bài tập đã có nhật ký lịch sử. Hãy hủy giáo án và tạo bản nháp mới.",
                        Map.of("workoutPlanId", planId, "workoutPlanDetailId", detailId,
                                "historyProtected", true));
            }
            Exercise exercise = exerciseRepository.findByIdAndActiveTrue(request.exerciseId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.EXERCISE_NOT_FOUND,
                            Map.of("exerciseId", request.exerciseId())));
            detail.update(exercise, request.plannedSets(), request.plannedReps(),
                    request.plannedRpe(), request.restSeconds(), request.notes());
            detailRepository.flush();
            WorkoutPlanExerciseResponse response = new WorkoutPlanExerciseResponse(
                    exercise.getId(), detail.getId(), exercise.getName(), detail.getExerciseOrder().intValue(),
                    detail.getPlannedSets().intValue(), detail.getPlannedReps().intValue(),
                    detail.getPlannedRpe(), detail.getRestSeconds().intValue(), detail.getNotes());
            return new WorkoutPlanExerciseUpdateResponse(response, Instant.now(clock));
        } catch (ObjectOptimisticLockingFailureException | OptimisticLockException
                 | PessimisticLockingFailureException | PessimisticLockException
                 | DataIntegrityViolationException exception) {
            throw new BusinessException(ErrorCode.CONCURRENT_UPDATE,
                    Map.of("workoutPlanId", planId, "workoutPlanDetailId", detailId,
                            "retryAfterReload", true));
        }
    }

    private Long requireMemberId(AuthenticatedUserPrincipal principal) {
        if (principal == null || principal.getId() == null || principal.getId() <= 0) {
            throw new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR);
        }
        return principal.getId();
    }
}
