package com.thinh.smartgym.workout.plan.dto;

import java.util.List;

public record WorkoutDayResponse(
        Integer dayNumber,
        String dayName,
        String focus,
        List<WorkoutPlanExerciseResponse> exercises
) {
    public WorkoutDayResponse {
        exercises = List.copyOf(exercises);
    }
}
