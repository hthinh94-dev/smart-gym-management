package com.thinh.smartgym.recommendation.dto;

import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import com.thinh.smartgym.recommendation.calculator.CalculatedTargets;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RecommendationResponse(
        Long recommendationId,
        Long workoutPlanId,
        String workoutPlanStatus,
        WorkoutPlanSource recommendationSource,
        String warningCode,
        Instant generatedAt,
        CalculatedTargets calculatedTargets,
        AiSuggestionResponse aiSuggestion
) {

    public record AiSuggestionResponse(
            String splitModel,
            String explanation,
            List<AiRecommendationResponse.WorkoutDay> workoutSchedule,
            AiRecommendationResponse.NutritionPlan nutritionPlan
    ) {
        public AiSuggestionResponse {
            workoutSchedule = workoutSchedule == null ? List.of() : List.copyOf(workoutSchedule);
        }
    }
}
