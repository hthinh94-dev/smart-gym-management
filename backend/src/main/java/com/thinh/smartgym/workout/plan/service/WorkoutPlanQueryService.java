package com.thinh.smartgym.workout.plan.service;

import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.plan.dto.WorkoutDayResponse;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanCurrentResponse;
import com.thinh.smartgym.workout.plan.dto.WorkoutPlanExerciseResponse;
import com.thinh.smartgym.workout.plan.entity.WorkoutDay;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlanExercise;
import com.thinh.smartgym.workout.plan.repository.WorkoutPlanRepository;
import com.thinh.smartgym.recommendation.repository.AiRecommendationRepository;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WorkoutPlanQueryService {

    private final WorkoutPlanRepository workoutPlanRepository;
    private final AccountStatusGuard accountStatusGuard;
    private final AiRecommendationRepository aiRecommendationRepository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public WorkoutPlanCurrentResponse getCurrentPlan(AuthenticatedUserPrincipal principal) {
        Long memberId = requireMemberId(principal);
        accountStatusGuard.validateAccountStatusByUserId(memberId);

        WorkoutPlan plan = workoutPlanRepository
                .findDetailedByMemberIdAndStatus(memberId, WorkoutPlanStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.CURRENT_WORKOUT_PLAN_NOT_FOUND,
                        "Không tìm thấy giáo án ACTIVE của hội viên.",
                        Map.of("requiredPlanStatus", WorkoutPlanStatus.ACTIVE.name())
                ));

        return toResponse(plan);
    }

    private Long requireMemberId(AuthenticatedUserPrincipal principal) {
        if (principal == null || principal.getId() == null || principal.getId() <= 0) {
            throw new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR);
        }
        return principal.getId();
    }

    private WorkoutPlanCurrentResponse toResponse(WorkoutPlan plan) {
        List<WorkoutDayResponse> schedule = plan.getWorkoutDays().stream()
                .sorted(Comparator.comparing(WorkoutDay::getDayNumber))
                .map(this::toDayResponse)
                .toList();

        return new WorkoutPlanCurrentResponse(
                plan.getId(),
                plan.getPlanName(),
                plan.getStatus(),
                plan.getRecommendationSource(),
                plan.getActivatedAt(),
                schedule,
                nutritionPlan(plan.getId())
        );
    }

    private AiRecommendationResponse.NutritionPlan nutritionPlan(Long workoutPlanId) {
        return aiRecommendationRepository.findByWorkoutPlan_Id(workoutPlanId)
                .map(recommendation -> {
                    try {
                        return objectMapper.readValue(recommendation.getAiSuggestion(),
                                AiRecommendationResponse.class).nutritionPlan();
                    } catch (com.fasterxml.jackson.core.JsonProcessingException exception) {
                        throw new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR,
                                "Dữ liệu thực đơn đã lưu không đúng contract.",
                                Map.of("workoutPlanId", workoutPlanId));
                    }
                }).orElse(null);
    }

    private WorkoutDayResponse toDayResponse(WorkoutDay day) {
        List<WorkoutPlanExerciseResponse> exercises = day.getPlanExercises().stream()
                .sorted(Comparator.comparing(WorkoutPlanExercise::getExerciseOrder))
                .map(this::toExerciseResponse)
                .toList();
        return new WorkoutDayResponse(day.getDayNumber().intValue(), day.getDayName(), day.getFocus(), exercises);
    }

    private WorkoutPlanExerciseResponse toExerciseResponse(WorkoutPlanExercise planExercise) {
        return new WorkoutPlanExerciseResponse(
                planExercise.getExercise().getId(),
                planExercise.getId(),
                planExercise.getExercise().getName(),
                planExercise.getExerciseOrder().intValue(),
                planExercise.getPlannedSets().intValue(),
                planExercise.getPlannedReps().intValue(),
                planExercise.getPlannedRpe(),
                planExercise.getRestSeconds().intValue(),
                planExercise.getNotes()
        );
    }
}
