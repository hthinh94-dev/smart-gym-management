package com.thinh.smartgym.workout.plan.dto;

import com.thinh.smartgym.common.enums.WorkoutPlanStatus;

import java.time.Instant;

public record WorkoutPlanActivationResponse(
        Long workoutPlanId,
        WorkoutPlanStatus previousStatus,
        WorkoutPlanStatus status,
        Long archivedWorkoutPlanId,
        Instant activatedAt
) {
}
