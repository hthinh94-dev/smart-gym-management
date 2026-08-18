package com.thinh.smartgym.recommendation.ai.prompt;

import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class RecommendationPromptBuilder {

    private final RecommendationInputSanitizer sanitizer = new RecommendationInputSanitizer();

    public String build(AiRecommendationRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        StringBuilder prompt = new StringBuilder(1200);
        prompt.append("Create a safe workout schedule and meal structure only.\n")
                .append("Goal: ").append(request.primaryGoal()).append('\n')
                .append("Fitness level: ").append(request.fitnessLevel()).append('\n')
                .append("Workout days: ").append(request.workoutDaysPerWeek()).append('\n')
                .append("Maximum session minutes: ").append(request.maxSessionMinutes()).append('\n')
                .append("Diet: ").append(request.dietaryPreference()).append('\n')
                .append("Meals per day: ").append(request.mealsPerDay()).append('\n')
                .append("Allergies: ").append(request.foodAllergies().stream()
                        .map(sanitizer::sanitize).toList()).append('\n')
                .append("Excluded foods: ").append(request.excludedFoods().stream()
                        .map(sanitizer::sanitize).toList()).append('\n')
                .append("Backend calculated targets: ").append(request.calculatedTargets()).append('\n')
                .append("Allowed exercises: ");
        request.exerciseWhitelist().forEach(exercise -> prompt
                .append(exercise.id()).append(':')
                .append(sanitizer.sanitize(exercise.name())).append(';'));
        prompt.append("\nAll exercise IDs must come from the whitelist. Do not return BMI, BMR, TDEE, calories or macros as AI-owned values.");
        return prompt.toString();
    }
}
