package com.thinh.smartgym.exercise.dto;

import com.thinh.smartgym.common.enums.BodyRegion;
import com.thinh.smartgym.common.enums.ContraindicationTag;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.Equipment;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.common.enums.MuscleGroup;

import java.time.Instant;
import java.util.List;

public record ExerciseResponse(
        Long id,
        String name,
        MuscleGroup primaryMuscleGroup,
        List<String> secondaryMuscleGroups,
        MovementPattern movementPattern,
        List<BodyRegion> targetBodyRegions,
        List<Equipment> equipmentRequired,
        DifficultyLevel difficultyLevel,
        List<ContraindicationTag> contraindicationTags,
        String instructionText,
        boolean isActive,
        Instant createdAt,
        Instant updatedAt
) {
}
