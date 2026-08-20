package com.thinh.smartgym.workout.plan.fallback;

import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.workout.plan.fallback.model.FallbackPlanDay;
import com.thinh.smartgym.workout.plan.fallback.model.FallbackPlanDraft;
import com.thinh.smartgym.workout.plan.fallback.model.FallbackPlanExercise;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Component
public class WorkoutPlanDraftValidator {

    private static final BigDecimal MIN_RPE = new BigDecimal("6.0");
    private static final BigDecimal MAX_RPE = new BigDecimal("9.0");

    public void validate(FallbackPlanDraft draft, int expectedWorkoutDays, Set<Long> exerciseWhitelist) {
        Objects.requireNonNull(draft, "draft is required");
        if (expectedWorkoutDays < 1 || expectedWorkoutDays > 7) {
            throw invalid("expectedWorkoutDays must be between 1 and 7");
        }
        if (draft.status() != WorkoutPlanStatus.DRAFT) {
            throw invalid("fallback workout plan must have DRAFT status");
        }
        if (draft.recommendationSource() != WorkoutPlanSource.FALLBACK_TEMPLATE) {
            throw invalid("fallback workout plan must use FALLBACK_TEMPLATE source");
        }
        requireText(draft.planName(), "planName");
        requireText(draft.splitModel(), "splitModel");
        Objects.requireNonNull(draft.goal(), "goal is required");

        Set<Long> allowedIds = exerciseWhitelist == null ? Set.of() : Set.copyOf(exerciseWhitelist);
        List<FallbackPlanDay> days = draft.workoutDays();
        if (days.size() != expectedWorkoutDays) {
            throw invalid("workout day count does not match member profile");
        }

        Set<Integer> dayNumbers = new HashSet<>();
        for (int dayIndex = 0; dayIndex < days.size(); dayIndex++) {
            FallbackPlanDay day = days.get(dayIndex);
            if (day == null || day.dayNumber() == null || day.dayNumber() != dayIndex + 1) {
                throw invalid("workout day numbers must be consecutive from 1 and ordered");
            }
            validateDay(day, allowedIds, dayNumbers);
        }
        for (int dayNumber = 1; dayNumber <= expectedWorkoutDays; dayNumber++) {
            if (!dayNumbers.contains(dayNumber)) {
                throw invalid("workout day numbers must be consecutive from 1");
            }
        }
    }

    private void validateDay(FallbackPlanDay day, Set<Long> allowedIds, Set<Integer> dayNumbers) {
        if (day == null || day.dayNumber() == null || day.dayNumber() < 1 || day.dayNumber() > 7
                || !dayNumbers.add(day.dayNumber())) {
            throw invalid("workout day number is invalid or duplicated");
        }
        requireText(day.dayName(), "dayName");
        if (day.exercises().isEmpty()) {
            throw invalid("each workout day must contain at least one exercise");
        }

        Set<Long> exerciseIds = new HashSet<>();
        Set<Integer> exerciseOrders = new HashSet<>();
        for (FallbackPlanExercise exercise : day.exercises()) {
            validateExercise(exercise, allowedIds, exerciseIds, exerciseOrders);
        }
        for (int order = 1; order <= day.exercises().size(); order++) {
            if (!exerciseOrders.contains(order)) {
                throw invalid("exercise order must be consecutive from 1 within each day");
            }
        }
    }

    private void validateExercise(
            FallbackPlanExercise exercise,
            Set<Long> allowedIds,
            Set<Long> exerciseIds,
            Set<Integer> exerciseOrders
    ) {
        if (exercise == null || exercise.exerciseId() == null || !allowedIds.contains(exercise.exerciseId())) {
            throw invalid("exercise is outside the member whitelist");
        }
        if (!exerciseIds.add(exercise.exerciseId())) {
            throw invalid("an exercise cannot be repeated within the same workout day");
        }
        requireText(exercise.exerciseName(), "exerciseName");
        if (exercise.exerciseOrder() == null || exercise.exerciseOrder() < 1
                || !exerciseOrders.add(exercise.exerciseOrder())) {
            throw invalid("exercise order is invalid or duplicated");
        }
        requireRange(exercise.plannedSets(), 1, 5, "plannedSets");
        requireRange(exercise.plannedReps(), 1, 30, "plannedReps");
        requireRange(exercise.restSeconds(), 30, 300, "restSeconds");
        if (exercise.plannedRpe() == null || exercise.plannedRpe().compareTo(MIN_RPE) < 0
                || exercise.plannedRpe().compareTo(MAX_RPE) > 0) {
            throw invalid("plannedRpe must be between 6.0 and 9.0");
        }
    }

    private void requireRange(Integer value, int min, int max, String field) {
        if (value == null || value < min || value > max) {
            throw invalid(field + " is outside the allowed range");
        }
    }

    private void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw invalid(field + " is required");
        }
    }

    private IllegalArgumentException invalid(String message) {
        return new IllegalArgumentException("Invalid fallback workout plan: " + message);
    }
}
