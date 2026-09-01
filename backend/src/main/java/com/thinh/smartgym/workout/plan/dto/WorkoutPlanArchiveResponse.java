package com.thinh.smartgym.workout.plan.dto;

import com.thinh.smartgym.common.enums.WorkoutPlanStatus;

import java.time.Instant;

public record WorkoutPlanArchiveResponse(
        Long workoutPlanId,
        WorkoutPlanStatus previousStatus,
        WorkoutPlanStatus status,
        Instant archivedAt
) {
}
