package com.thinh.smartgym.workout.plan.repository.projection;

import com.thinh.smartgym.common.enums.WorkoutPlanStatus;

public record WorkoutPlanLockSnapshot(
        Long id,
        WorkoutPlanStatus status,
        Long version
) {
}
