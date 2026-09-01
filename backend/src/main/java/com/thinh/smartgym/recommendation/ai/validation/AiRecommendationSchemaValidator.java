package com.thinh.smartgym.recommendation.ai.validation;

import com.thinh.smartgym.common.enums.DietaryPreference;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import com.thinh.smartgym.recommendation.service.RecommendationPreparation;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

@Component
public class AiRecommendationSchemaValidator {

    public void validate(AiRecommendationResponse response, RecommendationPreparation preparation) {
        if (response == null || response.workoutSchedule() == null || response.nutritionPlan() == null) {
            throw invalid("response structure is incomplete");
        }
        requireText(response.splitModel(), 100, "splitModel");
        requireText(response.explanation(), 2000, "explanation");
        int expectedDays = preparation.profile().getWorkoutDaysPerWeek();
        if (response.workoutSchedule().size() != expectedDays) {
            throw invalid("workout day count does not match profile");
        }

        Set<Long> whitelist = preparation.exerciseWhitelist().stream()
                .map(exercise -> exercise.getId()).collect(java.util.stream.Collectors.toSet());
        Set<Integer> days = new HashSet<>();
        for (int dayIndex = 0; dayIndex < response.workoutSchedule().size(); dayIndex++) {
            AiRecommendationResponse.WorkoutDay day = response.workoutSchedule().get(dayIndex);
            if (day == null || day.dayNumber() != dayIndex + 1 || !days.add(day.dayNumber())) {
                throw invalid("workout day numbers must be consecutive from 1 and ordered");
            }
            requireText(day.dayName(), 100, "dayName");
            range(day.recoveryDaysBeforeNext(), 1, 3, "recoveryDaysBeforeNext");
            if (day.exercises() == null || day.exercises().isEmpty()) {
                throw invalid("each workout day needs at least one exercise");
            }
            Set<Long> dayExercises = new HashSet<>();
            for (AiRecommendationResponse.WorkoutExercise exercise : day.exercises()) {
                if (exercise == null || exercise.exerciseId() == null || exercise.exerciseName() == null
                        || exercise.exerciseName().isBlank() || !whitelist.contains(exercise.exerciseId())
                        || !dayExercises.add(exercise.exerciseId())) {
                    throw invalid("exercise is outside whitelist or duplicated in a day");
                }
                requireText(exercise.exerciseName(), 150, "exerciseName");
                if (exercise.notes() != null && exercise.notes().length() > 500) {
                    throw invalid("notes exceeds maximum length");
                }
                range(exercise.plannedSets(), 1, 5, "plannedSets");
                range(exercise.plannedReps(), 1, 30, "plannedReps");
                range(exercise.restSeconds(), 30, 300, "restSeconds");
                if (exercise.plannedRpe() == null
                        || exercise.plannedRpe().compareTo(BigDecimal.valueOf(6)) < 0
                        || exercise.plannedRpe().compareTo(BigDecimal.valueOf(9)) > 0) {
                    throw invalid("plannedRpe is outside 6..9");
                }
            }
        }
        for (int dayNumber = 1; dayNumber <= expectedDays; dayNumber++) {
            if (!days.contains(dayNumber)) {
                throw invalid("workout day numbers must be consecutive from 1");
            }
        }
        validateMeals(response.nutritionPlan().mealStructure(), preparation);
    }

    private void validateMeals(
            java.util.List<AiRecommendationResponse.MealSuggestion> meals,
            RecommendationPreparation preparation
    ) {
        if (meals == null || meals.size() != preparation.profile().getMealsPerDay()) {
            throw invalid("meal count does not match profile");
        }
        Set<String> blocked = new HashSet<>();
        preparation.profile().getFoodAllergies().forEach(value -> blocked.add(value.toLowerCase(Locale.ROOT)));
        preparation.profile().getExcludedFoods().forEach(value -> blocked.add(value.toLowerCase(Locale.ROOT)));
        for (AiRecommendationResponse.MealSuggestion meal : meals) {
            if (meal == null || meal.mealName() == null || meal.mealName().isBlank()
                    || meal.foods() == null || meal.foods().isEmpty()) {
                throw invalid("meal structure is incomplete");
            }
            requireText(meal.mealName(), 100, "mealName");
            requireText(meal.description(), 1000, "description");
            try {
                LocalTime.parse(meal.timeSuggest());
            } catch (RuntimeException exception) {
                throw invalid("meal time must be HH:mm");
            }
            for (String food : meal.foods()) {
                String normalized = food == null ? "" : food.toLowerCase(Locale.ROOT);
                if (food == null || food.isBlank() || food.length() > 200
                        || !food.matches("(?iu)^.+\\s-\\s\\d+(?:[.,]\\d+)?\\s*(g|ml|piece|serving)$")
                        || blocked.stream().anyMatch(normalized::contains)
                        || violatesDiet(normalized, preparation.profile().getDietaryPreference())) {
                    throw invalid("meal contains an unsafe or incompatible food");
                }
            }
        }
    }

    private boolean violatesDiet(String food, DietaryPreference preference) {
        if (preference == DietaryPreference.VEGAN) {
            return containsAny(food, "trứng", "egg", "sữa", "milk", "thịt", "chicken", "beef", "fish", "cá");
        }
        if (preference == DietaryPreference.VEGETARIAN) {
            return containsAny(food, "thịt", "chicken", "beef", "pork", "fish", "cá", "seafood", "hải sản");
        }
        return false;
    }

    private boolean containsAny(String value, String... terms) {
        for (String term : terms) {
            if (value.contains(term)) return true;
        }
        return false;
    }

    private void range(int value, int min, int max, String field) {
        if (value < min || value > max) throw invalid(field + " is outside allowed range");
    }

    private void requireText(String value, int maxLength, String field) {
        if (value == null || value.isBlank() || value.length() > maxLength) {
            throw invalid(field + " is missing or exceeds maximum length");
        }
    }

    private AiRecommendationValidationException invalid(String message) {
        return new AiRecommendationValidationException(message);
    }
}
