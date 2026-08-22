package com.thinh.smartgym.progress.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ProgressAnalyticsResponse(
        List<BodyProgressPoint> timeseries,
        List<WorkoutFrequencyByWeek> workoutFrequencyByWeek,
        List<ExerciseWeightProgress> weightProgressByExercise
) {
    public record BodyProgressPoint(LocalDate recordDate, BigDecimal weightKg) {
    }

    public record WorkoutFrequencyByWeek(
            int isoWeekYear,
            int isoWeek,
            LocalDate weekStartDate,
            LocalDate weekEndDate,
            int trainingDays
    ) {
    }

    public record ExerciseWeightProgress(
            Long exerciseId,
            String exerciseName,
            List<ExerciseWeightPoint> points
    ) {
    }

    public record ExerciseWeightPoint(LocalDate logDate, BigDecimal maxWeightUsedKg) {
    }
}
