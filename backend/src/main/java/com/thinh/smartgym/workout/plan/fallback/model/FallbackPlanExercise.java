package com.thinh.smartgym.workout.plan.fallback.model;

import com.thinh.smartgym.common.enums.Equipment;

import java.math.BigDecimal;
import java.util.Set;

public record FallbackPlanExercise(
        Long exerciseId,
        String exerciseName,
        Integer exerciseOrder,
        Integer plannedSets,
        Integer plannedReps,
        BigDecimal plannedRpe,
        Integer restSeconds,
        Set<Equipment> equipmentRequired
) {
    public FallbackPlanExercise {
        equipmentRequired = equipmentRequired == null ? Set.of() : Set.copyOf(equipmentRequired);
    }
}
