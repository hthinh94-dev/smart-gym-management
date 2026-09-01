package com.thinh.smartgym.recommendation.ai.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = false)
public record AiRecommendationResponse(
        String splitModel,
        String explanation,
        List<WorkoutDay> workoutSchedule,
        NutritionPlan nutritionPlan
) {

    public AiRecommendationResponse {
        workoutSchedule = workoutSchedule == null ? List.of() : List.copyOf(workoutSchedule);
    }

    public record WorkoutDay(int dayNumber, String dayName, int recoveryDaysBeforeNext,
                             List<WorkoutExercise> exercises) {
        public WorkoutDay {
            if (recoveryDaysBeforeNext <= 0) {
                recoveryDaysBeforeNext = 1;
            }
            exercises = exercises == null ? List.of() : List.copyOf(exercises);
        }

        public WorkoutDay(int dayNumber, String dayName, List<WorkoutExercise> exercises) {
            this(dayNumber, dayName, 1, exercises);
        }
    }

    public record WorkoutExercise(
            Long exerciseId,
            String exerciseName,
            int plannedSets,
            int plannedReps,
            BigDecimal plannedRpe,
            int restSeconds,
            String notes
    ) {
    }

    public record NutritionPlan(List<MealSuggestion> mealStructure) {
        public NutritionPlan {
            mealStructure = mealStructure == null ? List.of() : List.copyOf(mealStructure);
        }
    }

    public record MealSuggestion(
            String mealName,
            String timeSuggest,
            List<String> foods,
            String description
    ) {
        public MealSuggestion {
            foods = foods == null ? List.of() : List.copyOf(foods);
        }
    }
}
