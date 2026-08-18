package com.thinh.smartgym.recommendation.ai.model;

import com.thinh.smartgym.common.enums.DietaryPreference;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.FitnessLevel;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.recommendation.calculator.CalculatedTargets;

import java.util.List;
import java.util.Set;

public record AiRecommendationRequest(
        FitnessGoal primaryGoal,
        Set<FitnessGoal> goals,
        FitnessLevel fitnessLevel,
        int workoutDaysPerWeek,
        int maxSessionMinutes,
        DietaryPreference dietaryPreference,
        int mealsPerDay,
        Set<String> foodAllergies,
        Set<String> excludedFoods,
        CalculatedTargets calculatedTargets,
        List<AllowedExercise> exerciseWhitelist
) {

    public AiRecommendationRequest {
        goals = goals == null ? Set.of() : Set.copyOf(goals);
        foodAllergies = foodAllergies == null ? Set.of() : Set.copyOf(foodAllergies);
        excludedFoods = excludedFoods == null ? Set.of() : Set.copyOf(excludedFoods);
        exerciseWhitelist = exerciseWhitelist == null ? List.of() : List.copyOf(exerciseWhitelist);
    }

    public record AllowedExercise(
            Long id,
            String name,
            MuscleGroup primaryMuscleGroup,
            MovementPattern movementPattern,
            DifficultyLevel difficultyLevel
    ) {
    }
}
