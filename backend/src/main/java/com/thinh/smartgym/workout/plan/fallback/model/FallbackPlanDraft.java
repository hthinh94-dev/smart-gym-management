package com.thinh.smartgym.workout.plan.fallback.model;

import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;

import java.util.List;

public record FallbackPlanDraft(
        String planName,
        String splitModel,
        FitnessGoal goal,
        WorkoutPlanStatus status,
        WorkoutPlanSource recommendationSource,
        String explanation,
        List<FallbackPlanDay> workoutDays
) {
    public FallbackPlanDraft {
        workoutDays = workoutDays == null ? List.of() : List.copyOf(workoutDays);
    }
}
