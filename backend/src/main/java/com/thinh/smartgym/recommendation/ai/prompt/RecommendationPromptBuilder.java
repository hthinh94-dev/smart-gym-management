package com.thinh.smartgym.recommendation.ai.prompt;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Comparator;
import java.util.Objects;

@Component
public class RecommendationPromptBuilder {

    private final RecommendationInputSanitizer sanitizer;
    private final ObjectMapper objectMapper;

    public RecommendationPromptBuilder(ObjectMapper objectMapper) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
        this.sanitizer = new RecommendationInputSanitizer();
    }

    public String build(AiRecommendationRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        ObjectNode input = objectMapper.createObjectNode();
        input.put("primaryGoal", request.primaryGoal().name());
        addEnumArray(input.putArray("fitnessGoals"), request.goals());
        input.put("fitnessLevel", request.fitnessLevel().name());
        input.put("workoutDaysPerWeek", request.workoutDaysPerWeek());
        input.put("maxSessionMinutes", request.maxSessionMinutes());
        addEnumArray(input.putArray("availableEquipment"), request.availableEquipment());
        addEnumArray(input.putArray("injuryConstraints"), request.injuryConstraints());
        input.put("mobilityLimitNotes", sanitizer.sanitize(request.mobilityLimitNotes(), 500));
        input.put("dietaryPreference", request.dietaryPreference().name());
        input.put("mealsPerDay", request.mealsPerDay());
        input.set("calculatedTargets", objectMapper.valueToTree(request.calculatedTargets()));
        addTextArray(input.putArray("foodAllergies"),
                sanitizer.sanitizeCollection(request.foodAllergies(), 10, 50));
        addTextArray(input.putArray("excludedFoods"),
                sanitizer.sanitizeCollection(request.excludedFoods(), 10, 50));

        ArrayNode whitelist = input.putArray("exerciseWhitelist");
        request.exerciseWhitelist().stream()
                .sorted(Comparator.comparing(AiRecommendationRequest.AllowedExercise::id))
                .forEach(exercise -> {
                    ObjectNode item = whitelist.addObject();
                    item.put("exerciseId", exercise.id());
                    item.put("exerciseName", sanitizer.sanitize(exercise.name(), 150));
                    item.put("primaryMuscleGroup", exercise.primaryMuscleGroup().name());
                    item.put("movementPattern", exercise.movementPattern().name());
                    item.put("difficultyLevel", exercise.difficultyLevel().name());
                    addEnumArray(item.putArray("equipmentRequired"), exercise.equipmentRequired());
                });

        try {
            return "Create a safe workout schedule and meal structure from INPUT_JSON.\n"
                    + "Return exactly one raw JSON object matching the supplied response schema. "
                    + "Do not use markdown, code fences, commentary, or fields outside the schema.\n"
                    + "Return exactly workoutDaysPerWeek workout days numbered consecutively from 1, "
                    + "set recoveryDaysBeforeNext to 1..3 based on level, frequency and muscle recovery, "
                    + "and return exactly mealsPerDay meals.\n"
                    + "Write explanation, exercise notes, and all recovery guidance in Vietnamese; keep splitModel and exercise names in English.\n"
                    + "Use only exerciseId values from exerciseWhitelist; never invent or duplicate an exerciseId "
                    + "within one day. Keep plannedSets in 1..5, plannedReps in 1..30, plannedRpe in 6..9, "
                    + "and restSeconds in 30..300.\n"
                    + "Obey equipment and injury constraints. Exclude every foodAllergies and excludedFoods item, "
                    + "respect dietaryPreference, format every meal time as HH:mm, and format every food as "
                    + "'<specific food> - <quantity> g' or '<specific drink> - <quantity> ml'.\n"
                    + "Do not calculate or return BMI, BMR, TDEE, calories, or macros; those values are owned by the backend.\n"
                    + "INPUT_JSON=" + objectMapper.writeValueAsString(input);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Recommendation prompt could not be created.", exception);
        }
    }

    private void addTextArray(ArrayNode target, Iterable<String> values) {
        values.forEach(target::add);
    }

    private void addEnumArray(ArrayNode target, Collection<? extends Enum<?>> values) {
        values.stream().map(Enum::name).sorted().forEach(target::add);
    }
}
