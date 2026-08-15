package com.thinh.smartgym.exercise.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.thinh.smartgym.common.enums.BodyRegion;
import com.thinh.smartgym.common.enums.ContraindicationTag;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.Equipment;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.common.enums.MuscleGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExerciseUpsertRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull MuscleGroup primaryMuscleGroup,
        List<MuscleGroup> secondaryMuscleGroups,
        @NotNull MovementPattern movementPattern,
        @NotEmpty List<BodyRegion> targetBodyRegions,
        List<Equipment> equipmentRequired,
        @NotNull DifficultyLevel difficultyLevel,
        List<ContraindicationTag> contraindicationTags,
        @NotBlank String instructionText
) {
}
