package com.thinh.smartgym.workout.plan.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record WorkoutPlanExerciseUpdateRequest(
        @NotNull @Min(1) Long exerciseId,
        @NotNull @Min(1) @Max(5) Integer plannedSets,
        @NotNull @Min(1) @Max(30) Integer plannedReps,
        @NotNull @DecimalMin("6.0") @DecimalMax("9.0") BigDecimal plannedRpe,
        @NotNull @Min(30) @Max(300) Integer restSeconds,
        @Size(max = 500) String notes
) {
}
