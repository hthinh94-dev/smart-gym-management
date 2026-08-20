package com.thinh.smartgym.workout.plan.fallback;

import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.workout.plan.fallback.model.FallbackPlanDay;
import com.thinh.smartgym.workout.plan.fallback.model.FallbackPlanDraft;
import com.thinh.smartgym.workout.plan.fallback.model.FallbackPlanExercise;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WorkoutPlanDraftValidatorTest {

    private final WorkoutPlanDraftValidator validator = new WorkoutPlanDraftValidator();

    @Test
    void validate_acceptsCompleteSafeDraft() {
        FallbackPlanDraft draft = draft(List.of(
                day(1, exercise(1L, 1, 3, 10, "7.0", 90)),
                day(2, exercise(2L, 1, 4, 8, "8.0", 120))
        ));

        assertThatCode(() -> validator.validate(draft, 2, Set.of(1L, 2L)))
                .doesNotThrowAnyException();
    }

    @Test
    void validate_rejectsPlannedValueOutsideBusinessRange() {
        FallbackPlanDraft draft = draft(List.of(
                day(1, exercise(1L, 1, 6, 10, "7.0", 90))
        ));

        assertThatThrownBy(() -> validator.validate(draft, 1, Set.of(1L)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("plannedSets");
    }

    @Test
    void validate_rejectsDuplicateExerciseWithinDay() {
        FallbackPlanDraft draft = draft(List.of(
                day(1,
                        exercise(1L, 1, 3, 10, "7.0", 90),
                        exercise(1L, 2, 3, 10, "7.0", 90))
        ));

        assertThatThrownBy(() -> validator.validate(draft, 1, Set.of(1L)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("repeated");
    }

    @Test
    void validate_rejectsExerciseOutsideWhitelist() {
        FallbackPlanDraft draft = draft(List.of(day(1, exercise(99L, 1, 3, 10, "7.0", 90))));

        assertThatThrownBy(() -> validator.validate(draft, 1, Set.of(1L)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("whitelist");
    }

    @Test
    void validate_rejectsWrongWorkoutDayCount() {
        FallbackPlanDraft draft = draft(List.of(day(1, exercise(1L, 1, 3, 10, "7.0", 90))));

        assertThatThrownBy(() -> validator.validate(draft, 2, Set.of(1L)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("day count");
    }

    @Test
    void validate_rejectsConsecutiveWorkoutDaysWhenListOrderIsWrong() {
        FallbackPlanDraft draft = draft(List.of(
                day(2, exercise(2L, 1, 3, 10, "7.0", 90)),
                day(1, exercise(1L, 1, 3, 10, "7.0", 90))
        ));

        assertThatThrownBy(() -> validator.validate(draft, 2, Set.of(1L, 2L)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ordered");
    }

    private FallbackPlanDraft draft(List<FallbackPlanDay> days) {
        return new FallbackPlanDraft(
                "Fallback Plan", "Full Body", FitnessGoal.MAINTAIN,
                WorkoutPlanStatus.DRAFT, WorkoutPlanSource.FALLBACK_TEMPLATE,
                "Generated from safe exercises.", days
        );
    }

    private FallbackPlanDay day(int dayNumber, FallbackPlanExercise... exercises) {
        return new FallbackPlanDay(dayNumber, "Workout Day " + dayNumber, "Full Body", List.of(exercises));
    }

    private FallbackPlanExercise exercise(
            Long exerciseId,
            int order,
            int sets,
            int reps,
            String rpe,
            int restSeconds
    ) {
        return new FallbackPlanExercise(
                exerciseId, "Exercise " + exerciseId, order, sets, reps,
                new BigDecimal(rpe), restSeconds, Set.of()
        );
    }
}
