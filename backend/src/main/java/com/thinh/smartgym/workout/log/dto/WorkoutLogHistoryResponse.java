package com.thinh.smartgym.workout.log.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record WorkoutLogHistoryResponse(
        Long exerciseId, String exerciseName, List<ExerciseHistoryItem> history
) {
    public record ExerciseHistoryItem(
            LocalDate logDate, BigDecimal maxWeightUsedKg, Integer totalSets,
            BigDecimal avgReps, BigDecimal avgRpe
    ) {}
}
