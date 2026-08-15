package com.thinh.smartgym.exercise.entity;

import com.thinh.smartgym.common.enums.BodyRegion;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.Equipment;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.common.enums.MovementPattern;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ExerciseTest {

    @Test
    void newExercise_defaultsActiveAndCopiesCollections() {
        Exercise exercise = new Exercise(
                "Push-Up", "push-up", MuscleGroup.CHEST, Set.of(MuscleGroup.ARMS),
                MovementPattern.PUSH, Set.of(BodyRegion.UPPER_BODY), Set.of(),
                DifficultyLevel.BEGINNER, Set.of(), "Keep the body straight."
        );

        assertThat(exercise.isActive()).isTrue();
        assertThat(exercise.getEquipmentRequired()).isEmpty();
        assertThat(exercise.getTargetBodyRegions()).containsExactly(BodyRegion.UPPER_BODY);
    }

    @Test
    void deactivateChangesOnlyActiveFlag() {
        Exercise exercise = new Exercise(
                "Push-Up", "push-up", MuscleGroup.CHEST, Set.of(), MovementPattern.PUSH,
                Set.of(BodyRegion.UPPER_BODY), Set.of(Equipment.BENCH), DifficultyLevel.BEGINNER,
                Set.of(), "Keep the body straight."
        );

        exercise.deactivate();

        assertThat(exercise.isActive()).isFalse();
        assertThat(exercise.getName()).isEqualTo("Push-Up");
        assertThat(exercise.getNormalizedName()).isEqualTo("push-up");
    }
}
