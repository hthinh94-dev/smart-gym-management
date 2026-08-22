package com.thinh.smartgym.workout.log.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WorkoutLogUpsertRequest(
        @NotNull Long exerciseId,
        @NotNull Long workoutPlanDetailId,
        @NotNull LocalDate logDate,
        @NotNull @Min(1) @Max(10) Integer actualSets,
        @NotNull @Min(1) @Max(100) Integer actualReps,
        @NotNull @DecimalMin("0.0") BigDecimal weightUsedKg,
        @NotNull @DecimalMin("1.0") @DecimalMax("10.0") BigDecimal actualRpe,
        @Size(max = 1000) String notes
) {}
