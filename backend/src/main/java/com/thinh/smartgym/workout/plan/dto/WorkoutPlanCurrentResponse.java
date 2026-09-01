package com.thinh.smartgym.workout.plan.dto;

import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;

import java.time.Instant;
import java.util.List;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;

public record WorkoutPlanCurrentResponse(
        Long workoutPlanId,
        String planName,
        WorkoutPlanStatus status,
        WorkoutPlanSource recommendationSource,
        Instant activatedAt,
        List<WorkoutDayResponse> workoutSchedule,
        AiRecommendationResponse.NutritionPlan nutritionPlan
) {
    public WorkoutPlanCurrentResponse {
        workoutSchedule = List.copyOf(workoutSchedule);
    }

    public WorkoutPlanCurrentResponse(Long workoutPlanId, String planName,
            WorkoutPlanStatus status, WorkoutPlanSource recommendationSource,
            Instant activatedAt, List<WorkoutDayResponse> workoutSchedule) {
        this(workoutPlanId, planName, status, recommendationSource, activatedAt,
                workoutSchedule, null);
    }
}
