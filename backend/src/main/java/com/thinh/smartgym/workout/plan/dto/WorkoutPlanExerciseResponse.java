package com.thinh.smartgym.workout.plan.dto;

import java.math.BigDecimal;

public record WorkoutPlanExerciseResponse(
        Long exerciseId,
        Long workoutPlanDetailId,
        String exerciseName,
        Integer exerciseOrder,
        Integer plannedSets,
        Integer plannedReps,
        BigDecimal plannedRpe,
        Integer restSeconds,
        String notes
) {
}
