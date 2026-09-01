package com.thinh.smartgym.recommendation.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import com.thinh.smartgym.recommendation.calculator.CalculatedTargets;
import com.thinh.smartgym.recommendation.dto.RecommendationResponse;
import com.thinh.smartgym.recommendation.entity.AiRecommendation;
import com.thinh.smartgym.recommendation.entity.NutritionMealSuggestion;
import com.thinh.smartgym.recommendation.repository.AiRecommendationRepository;
import com.thinh.smartgym.workout.plan.entity.WorkoutDay;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlanExercise;
import com.thinh.smartgym.workout.plan.repository.WorkoutPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationPersistenceService {

    private final WorkoutPlanRepository workoutPlanRepository;
    private final AiRecommendationRepository aiRecommendationRepository;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    @Transactional
    public RecommendationResponse persist(
            RecommendationPreparation preparation,
            AiRecommendationResponse suggestion,
            WorkoutPlanSource source,
            String warningCode
    ) {
        try {
            Map<Long, Exercise> exercises = preparation.exerciseWhitelist().stream()
                    .collect(Collectors.toMap(Exercise::getId, Function.identity()));
            WorkoutPlan plan = new WorkoutPlan(
                    preparation.profile().getUser(),
                    "Smart Gym Recommendation",
                    suggestion.splitModel(),
                    mapWorkoutGoal(preparation.profile().getFitnessGoal()),
                    suggestion.explanation(),
                    WorkoutPlanStatus.DRAFT,
                    source,
                    null
            );
            for (AiRecommendationResponse.WorkoutDay responseDay : suggestion.workoutSchedule()) {
                WorkoutDay day = new WorkoutDay(plan, responseDay.dayNumber(), responseDay.dayName(),
                        "Nghỉ " + responseDay.recoveryDaysBeforeNext() + " ngày trước buổi tập tiếp theo.");
                plan.addWorkoutDay(day);
                int order = 1;
                for (AiRecommendationResponse.WorkoutExercise responseExercise : responseDay.exercises()) {
                    Exercise exercise = exercises.get(responseExercise.exerciseId());
                    if (exercise == null) {
                        throw new BusinessException(ErrorCode.RECOMMENDATION_GENERATION_FAILED);
                    }
                    WorkoutPlanExercise planExercise = new WorkoutPlanExercise(
                            day,
                            exercise,
                            order++,
                            responseExercise.plannedSets(),
                            responseExercise.plannedReps(),
                            responseExercise.plannedRpe(),
                            responseExercise.restSeconds(),
                            responseExercise.notes()
                    );
                    day.addPlanExercise(planExercise);
                }
            }
            workoutPlanRepository.saveAndFlush(plan);

            AiRecommendation recommendation = new AiRecommendation(
                    preparation.profile().getUser(),
                    plan,
                    source,
                    source == WorkoutPlanSource.AI_GENERATED ? "VALIDATED" : "FALLBACK_APPLIED",
                    warningCode,
                    objectMapper.writeValueAsString(preparation.calculatedTargets()),
                    objectMapper.writeValueAsString(suggestion)
            );
            for (int index = 0; index < suggestion.nutritionPlan().mealStructure().size(); index++) {
                AiRecommendationResponse.MealSuggestion meal = suggestion.nutritionPlan().mealStructure().get(index);
                NutritionMealSuggestion mealEntity = new NutritionMealSuggestion(
                        recommendation,
                        meal.mealName(),
                        meal.timeSuggest(),
                        objectMapper.writeValueAsString(meal.foods()),
                        meal.description(),
                        index + 1
                );
                recommendation.addMealSuggestion(mealEntity);
            }
            aiRecommendationRepository.saveAndFlush(recommendation);
            Instant generatedAt = Instant.now(clock);
            return toResponse(recommendation, preparation.calculatedTargets(), suggestion, generatedAt);
        } catch (JsonProcessingException | RuntimeException exception) {
            if (exception instanceof BusinessException businessException) {
                throw businessException;
            }
            throw new BusinessException(
                    ErrorCode.RECOMMENDATION_GENERATION_FAILED,
                    Map.of("recommendationPersisted", false, "retryable", true)
            );
        }
    }

    @Transactional(readOnly = true)
    public RecommendationResponse toResponse(AiRecommendation recommendation) {
        try {
            CalculatedTargets targets = objectMapper.readValue(recommendation.getCalculatedTargets(), CalculatedTargets.class);
            AiRecommendationResponse suggestion = objectMapper.readValue(
                    recommendation.getAiSuggestion(), AiRecommendationResponse.class);
            return toResponse(recommendation, targets, suggestion, recommendation.getCreatedAt());
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.RECOMMENDATION_GENERATION_FAILED);
        }
    }

    private RecommendationResponse toResponse(
            AiRecommendation recommendation,
            CalculatedTargets targets,
            AiRecommendationResponse suggestion,
            Instant generatedAt
    ) {
        return new RecommendationResponse(
                recommendation.getId(),
                recommendation.getWorkoutPlan().getId(),
                recommendation.getWorkoutPlan().getStatus().name(),
                recommendation.getRecommendationSource(),
                recommendation.getWarningCode(),
                generatedAt,
                targets,
                new RecommendationResponse.AiSuggestionResponse(
                        suggestion.splitModel(), suggestion.explanation(),
                        suggestion.workoutSchedule(), suggestion.nutritionPlan()
                )
        );
    }

    private FitnessGoal mapWorkoutGoal(FitnessGoal goal) {
        if (goal == null) return FitnessGoal.MAINTAIN;
        if (goal.requiresCalorieSurplus()) return FitnessGoal.BULK;
        if (goal.requiresCalorieDeficit()) return FitnessGoal.CUT;
        return FitnessGoal.MAINTAIN;
    }
}
