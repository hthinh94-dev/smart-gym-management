package com.thinh.smartgym.workout.plan.service;

import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanArchiveResponse;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
import com.thinh.smartgym.workout.plan.repository.WorkoutPlanRepository;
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
public class WorkoutPlanArchiveService {

    private final WorkoutPlanRepository workoutPlanRepository;
    private final AccountStatusGuard accountStatusGuard;
    private final Clock clock;

    @Transactional
    public WorkoutPlanArchiveResponse archive(AuthenticatedUserPrincipal principal, Long workoutPlanId) {
        Long memberId = requireMemberId(principal);
        if (workoutPlanId == null || workoutPlanId <= 0) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    Map.of("field", "id", "constraint", "ID giáo án phải lớn hơn 0."));
        }
        accountStatusGuard.validateAccountStatusByUserId(memberId);
        try {
            WorkoutPlan plan = workoutPlanRepository.findByIdAndMemberIdForUpdate(workoutPlanId, memberId)
                    .orElseThrow(() -> notFound(workoutPlanId));
            WorkoutPlanStatus previousStatus = plan.getStatus();
            if (previousStatus == WorkoutPlanStatus.ARCHIVED) {
                throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                        "Giáo án đã được hủy trước đó.",
                        Map.of("workoutPlanId", workoutPlanId, "currentStatus", previousStatus.name()));
            }
            plan.archive();
            workoutPlanRepository.flush();
            return new WorkoutPlanArchiveResponse(workoutPlanId, previousStatus,
                    WorkoutPlanStatus.ARCHIVED, Instant.now(clock));
        } catch (ObjectOptimisticLockingFailureException | OptimisticLockException
                 | PessimisticLockingFailureException | PessimisticLockException
                 | DataIntegrityViolationException exception) {
            throw new BusinessException(ErrorCode.CONCURRENT_UPDATE,
                    Map.of("workoutPlanId", workoutPlanId, "retryAfterReload", true));
        }
    }

    private Long requireMemberId(AuthenticatedUserPrincipal principal) {
        if (principal == null || principal.getId() == null || principal.getId() <= 0) {
            throw new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR);
        }
        return principal.getId();
    }

    private BusinessException notFound(Long workoutPlanId) {
        return new BusinessException(ErrorCode.CURRENT_WORKOUT_PLAN_NOT_FOUND,
                "Không tìm thấy giáo án thuộc hội viên hiện tại.",
                Map.of("workoutPlanId", workoutPlanId));
    }
}
