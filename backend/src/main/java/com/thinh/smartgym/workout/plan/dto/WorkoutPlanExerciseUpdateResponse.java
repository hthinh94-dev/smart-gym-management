package com.thinh.smartgym.workout.plan.dto;

import java.time.Instant;

public record WorkoutPlanExerciseUpdateResponse(
        WorkoutPlanExerciseResponse exercise,
        Instant updatedAt
) {
}
