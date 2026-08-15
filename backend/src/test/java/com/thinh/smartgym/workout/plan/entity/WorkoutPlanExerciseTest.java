package com.thinh.smartgym.workout.plan.entity;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.BodyRegion;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.exercise.entity.Exercise;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WorkoutPlanExerciseTest {

    @ParameterizedTest
    @MethodSource("invalidValues")
    void plannedValuesOutsideV5BoundariesAreRejected(
            int order, int sets, int reps, String rpe, int rest
    ) throws Exception {
        Table table = WorkoutPlanExercise.class.getAnnotation(Table.class);
        assertThat(table.name()).isEqualTo("workout_plan_exercises");
        assertThat(table.uniqueConstraints()).extracting(constraint -> constraint.name())
                .containsExactlyInAnyOrder(
                        "uk_workout_plan_exercises_day_order",
                        "uk_workout_plan_exercises_day_exercise"
                );
        assertThat(WorkoutPlanExercise.class.getDeclaredField("exercise")
                .getAnnotation(ManyToOne.class).cascade()).isEmpty();
        assertThatThrownBy(() -> new WorkoutPlanExercise(
                day(), exercise(), order, sets, reps, new BigDecimal(rpe), rest, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    static Stream<Arguments> invalidValues() {
        return Stream.of(
                Arguments.of(0, 3, 10, "7.0", 60),
                Arguments.of(1, 0, 10, "7.0", 60),
                Arguments.of(1, 6, 10, "7.0", 60),
                Arguments.of(1, 3, 0, "7.0", 60),
                Arguments.of(1, 3, 31, "7.0", 60),
                Arguments.of(1, 3, 10, "5.9", 60),
                Arguments.of(1, 3, 10, "9.1", 60),
                Arguments.of(1, 3, 10, "7.0", 29),
                Arguments.of(1, 3, 10, "7.0", 301)
        );
    }

    private WorkoutDay day() {
        User member = new User("Member", "plan-exercise@test.local", "hash", AccountStatus.ACTIVE);
        WorkoutPlan plan = new WorkoutPlan(member, "Plan", "Full Body", FitnessGoal.MAINTAIN,
                null, WorkoutPlanStatus.DRAFT, WorkoutPlanSource.MANUAL, null);
        return new WorkoutDay(plan, 1, "Day 1", "Full Body");
    }

    private Exercise exercise() {
        return new Exercise("Squat", "squat", MuscleGroup.LEGS, Set.of(), MovementPattern.SQUAT,
                Set.of(BodyRegion.LOWER_BODY), Set.of(), DifficultyLevel.BEGINNER, Set.of(), "Squat.");
    }
}
