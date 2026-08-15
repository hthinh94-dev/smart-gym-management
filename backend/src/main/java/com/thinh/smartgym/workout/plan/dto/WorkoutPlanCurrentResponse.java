package com.thinh.smartgym.workout.plan.dto;

import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;

import java.time.Instant;
import java.util.List;

public record WorkoutPlanCurrentResponse(
        Long workoutPlanId,
        String planName,
        WorkoutPlanStatus status,
        WorkoutPlanSource recommendationSource,
        Instant activatedAt,
        List<WorkoutDayResponse> workoutSchedule
) {
    public WorkoutPlanCurrentResponse {
        workoutSchedule = List.copyOf(workoutSchedule);
    }
}
