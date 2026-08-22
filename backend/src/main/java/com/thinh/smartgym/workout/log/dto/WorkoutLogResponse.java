package com.thinh.smartgym.workout.log.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record WorkoutLogResponse(
        Long logId, Long memberId, Long exerciseId, String exerciseName,
        Long workoutPlanDetailId, LocalDate logDate, Integer actualSets,
        Integer actualReps, BigDecimal weightUsedKg, BigDecimal actualRpe,
        String notes, Instant createdAt, Instant updatedAt
) {}
