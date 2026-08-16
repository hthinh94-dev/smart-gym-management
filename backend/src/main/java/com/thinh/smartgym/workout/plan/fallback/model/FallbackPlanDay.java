package com.thinh.smartgym.workout.plan.fallback.model;

import java.util.List;

public record FallbackPlanDay(
        Integer dayNumber,
        String dayName,
        String focus,
        List<FallbackPlanExercise> exercises
) {
    public FallbackPlanDay {
        exercises = exercises == null ? List.of() : List.copyOf(exercises);
    }
}
