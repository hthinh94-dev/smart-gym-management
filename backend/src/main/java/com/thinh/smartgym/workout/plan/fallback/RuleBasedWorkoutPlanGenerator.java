package com.thinh.smartgym.workout.plan.fallback;

import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.FitnessLevel;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.member.entity.MemberProfile;
import com.thinh.smartgym.workout.plan.fallback.model.FallbackPlanDay;
import com.thinh.smartgym.workout.plan.fallback.model.FallbackPlanDraft;
import com.thinh.smartgym.workout.plan.fallback.model.FallbackPlanExercise;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RuleBasedWorkoutPlanGenerator {

    private static final int MAX_EXERCISES_PER_DAY = 6;
    private static final int MINUTES_PER_EXERCISE = 12;

    private final ExerciseWhitelistService exerciseWhitelistService;
    private final WorkoutPlanDraftValidator draftValidator;

    public Optional<FallbackPlanDraft> generate(MemberProfile profile) {
        Objects.requireNonNull(profile, "profile is required");
        return generate(profile, exerciseWhitelistService.findSafeExercises(profile));
    }

    public Optional<FallbackPlanDraft> generate(MemberProfile profile, List<Exercise> whitelist) {
        Objects.requireNonNull(profile, "profile is required");
        int workoutDays = requireWorkoutDays(profile.getWorkoutDaysPerWeek());
        whitelist = whitelist == null ? List.of() : List.copyOf(whitelist);
        if (whitelist.isEmpty()) {
            return Optional.empty();
        }

        int exerciseCount = exercisesPerDay(profile.getMaxSessionMinutes(), whitelist.size());
        TrainingParameters parameters = parametersFor(profile.getFitnessLevel());
        List<FallbackPlanDay> days = new ArrayList<>(workoutDays);
        for (int dayIndex = 0; dayIndex < workoutDays; dayIndex++) {
            days.add(createDay(dayIndex, whitelist, exerciseCount, parameters));
        }

        FitnessGoal workoutGoal = mapWorkoutGoal(profile.getFitnessGoal());
        FallbackPlanDraft draft = new FallbackPlanDraft(
                "Personalized " + workoutDays + "-Day Fallback Plan",
                workoutDays + "-Day Full Body Rotation",
                workoutGoal,
                WorkoutPlanStatus.DRAFT,
                WorkoutPlanSource.FALLBACK_TEMPLATE,
                "Rule-based plan generated from the member exercise whitelist.",
                days
        );
        Set<Long> whitelistIds = whitelist.stream()
                .map(Exercise::getId)
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
        draftValidator.validate(draft, workoutDays, whitelistIds);
        return Optional.of(draft);
    }

    private FallbackPlanDay createDay(
            int dayIndex,
            List<Exercise> whitelist,
            int exerciseCount,
            TrainingParameters parameters
    ) {
        List<FallbackPlanExercise> exercises = new ArrayList<>(exerciseCount);
        for (int offset = 0; offset < exerciseCount; offset++) {
            Exercise exercise = whitelist.get((dayIndex + offset) % whitelist.size());
            exercises.add(new FallbackPlanExercise(
                    exercise.getId(),
                    exercise.getName(),
                    offset + 1,
                    parameters.sets(),
                    parameters.reps(),
                    parameters.rpe(),
                    parameters.restSeconds(),
                    exercise.getEquipmentRequired()
            ));
        }
        int dayNumber = dayIndex + 1;
        return new FallbackPlanDay(dayNumber, "Workout Day " + dayNumber, "Full Body", exercises);
    }

    private int exercisesPerDay(Short maxSessionMinutes, int whitelistSize) {
        int sessionMinutes = maxSessionMinutes == null ? MINUTES_PER_EXERCISE : maxSessionMinutes;
        int sessionCapacity = Math.max(1, sessionMinutes / MINUTES_PER_EXERCISE);
        return Math.min(whitelistSize, Math.min(MAX_EXERCISES_PER_DAY, sessionCapacity));
    }

    private TrainingParameters parametersFor(FitnessLevel fitnessLevel) {
        return switch (fitnessLevel == null ? FitnessLevel.BEGINNER : fitnessLevel) {
            case BEGINNER -> new TrainingParameters(3, 10, new BigDecimal("6.5"), 90);
            case INTERMEDIATE -> new TrainingParameters(4, 10, new BigDecimal("7.5"), 90);
            case ADVANCED -> new TrainingParameters(4, 8, new BigDecimal("8.0"), 120);
        };
    }

    private FitnessGoal mapWorkoutGoal(FitnessGoal profileGoal) {
        if (profileGoal == null) {
            return FitnessGoal.MAINTAIN;
        }
        if (profileGoal.requiresCalorieSurplus()) {
            return FitnessGoal.BULK;
        }
        if (profileGoal.requiresCalorieDeficit()) {
            return FitnessGoal.CUT;
        }
        return FitnessGoal.MAINTAIN;
    }

    private int requireWorkoutDays(Byte workoutDays) {
        if (workoutDays == null || workoutDays < 1 || workoutDays > 7) {
            throw new IllegalArgumentException("workoutDaysPerWeek must be between 1 and 7");
        }
        return workoutDays.intValue();
    }

    private record TrainingParameters(int sets, int reps, BigDecimal rpe, int restSeconds) {
    }
}
