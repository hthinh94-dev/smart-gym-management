package com.thinh.smartgym.recommendation.service;

import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import com.thinh.smartgym.recommendation.ai.port.AiProviderException;
import com.thinh.smartgym.recommendation.ai.port.AiRecommendationClient;
import com.thinh.smartgym.recommendation.ai.validation.AiRecommendationSchemaValidator;
import com.thinh.smartgym.recommendation.ai.validation.AiRecommendationValidationException;
import com.thinh.smartgym.recommendation.dto.RecommendationResponse;
import com.thinh.smartgym.recommendation.fallback.FallbackMealPlanGenerator;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.plan.fallback.RuleBasedWorkoutPlanGenerator;
import com.thinh.smartgym.workout.plan.fallback.model.FallbackPlanDraft;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private static final int MAX_AI_GENERATION_ATTEMPTS = 2;

    private final RecommendationPrecheckService precheckService;
    private final AiRecommendationClient aiRecommendationClient;
    private final AiRecommendationSchemaValidator schemaValidator;
    private final RuleBasedWorkoutPlanGenerator fallbackGenerator;
    private final FallbackMealPlanGenerator fallbackMealPlanGenerator;
    private final RecommendationPersistenceService persistenceService;
    private final com.thinh.smartgym.recommendation.repository.AiRecommendationRepository recommendationRepository;
    private final AccountStatusGuard accountStatusGuard;

    @Transactional
    public RecommendationResponse generate(AuthenticatedUserPrincipal principal) {
        RecommendationPreparation preparation = precheckService.prepare(principal);
        AiRecommendationResponse suggestion;
        WorkoutPlanSource source;
        String warningCode;
        try {
            suggestion = requestValidatedAiRecommendation(preparation);
            source = WorkoutPlanSource.AI_GENERATED;
            warningCode = null;
        } catch (AiProviderException exception) {
            warningCode = exception.getFailure() == AiProviderException.Failure.INVALID_RESPONSE
                    ? "AI_RESPONSE_INVALID"
                    : "AI_TIMEOUT";
            suggestion = fallback(preparation, warningCode);
            source = WorkoutPlanSource.FALLBACK_TEMPLATE;
        } catch (IllegalStateException exception) {
            suggestion = fallback(preparation, "AI_TIMEOUT");
            source = WorkoutPlanSource.FALLBACK_TEMPLATE;
            warningCode = "AI_TIMEOUT";
        } catch (AiRecommendationValidationException exception) {
            suggestion = fallback(preparation, "AI_RESPONSE_INVALID");
            source = WorkoutPlanSource.FALLBACK_TEMPLATE;
            warningCode = "AI_RESPONSE_INVALID";
        }
        return persistenceService.persist(preparation, suggestion, source, warningCode);
    }

    private AiRecommendationResponse requestValidatedAiRecommendation(RecommendationPreparation preparation) {
        AiRecommendationValidationException lastValidationFailure = null;
        for (int attempt = 1; attempt <= MAX_AI_GENERATION_ATTEMPTS; attempt++) {
            AiRecommendationResponse suggestion =
                    aiRecommendationClient.requestRecommendation(preparation.aiRequest());
            suggestion = enrichNutritionTargets(suggestion, preparation);
            try {
                schemaValidator.validate(suggestion, preparation);
                return suggestion;
            } catch (AiRecommendationValidationException exception) {
                lastValidationFailure = exception;
                log.warn("AI recommendation failed business validation on generation attempt {}: {}",
                        attempt, exception.getMessage());
                if (attempt == MAX_AI_GENERATION_ATTEMPTS) {
                    throw exception;
                }
            }
        }
        throw lastValidationFailure == null
                ? new AiRecommendationValidationException("AI recommendation validation failed")
                : lastValidationFailure;
    }

    @Transactional(readOnly = true)
    public RecommendationResponse getLatest(AuthenticatedUserPrincipal principal) {
        Long memberId = requireMemberId(principal);
        accountStatusGuard.validateAccountStatusByUserId(memberId);
        return recommendationRepository.findTopByMember_IdOrderByCreatedAtDesc(memberId)
                .map(persistenceService::toResponse)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.CURRENT_WORKOUT_PLAN_NOT_FOUND,
                        "Chưa có lộ trình đề xuất nào của hội viên.",
                        java.util.Map.of("recommendationPersisted", false)
                ));
    }

    private AiRecommendationResponse fallback(RecommendationPreparation preparation, String warningCode) {
        try {
            FallbackPlanDraft workoutDraft = fallbackGenerator
                    .generate(preparation.profile(), preparation.exerciseWhitelist())
                    .orElseThrow(() -> generationFailed(warningCode));
            AiRecommendationResponse.NutritionPlan nutrition = fallbackMealPlanGenerator.generate(preparation.profile());
            if (nutrition == null) {
                throw generationFailed(warningCode);
            }
            List<AiRecommendationResponse.WorkoutDay> days = workoutDraft.workoutDays().stream()
                    .map(day -> new AiRecommendationResponse.WorkoutDay(
                            day.dayNumber(),
                            day.dayName(),
                            recoveryDays(preparation.profile().getWorkoutDaysPerWeek()),
                            day.exercises().stream()
                                    .map(exercise -> new AiRecommendationResponse.WorkoutExercise(
                                            exercise.exerciseId(),
                                            exercise.exerciseName(),
                                            exercise.plannedSets(),
                                            exercise.plannedReps(),
                                            exercise.plannedRpe(),
                                            exercise.restSeconds(),
                                            "Lịch tập mẫu an toàn theo whitelist."
                                    )).toList()
                    )).toList();
            AiRecommendationResponse response = new AiRecommendationResponse(
                    workoutDraft.splitModel(), workoutDraft.explanation(), days, nutrition
            );
            response = enrichNutritionTargets(response, preparation);
            schemaValidator.validate(response, preparation);
            return response;
        } catch (BusinessException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw generationFailed(warningCode);
        }
    }

    private AiRecommendationResponse enrichNutritionTargets(
            AiRecommendationResponse response,
            RecommendationPreparation preparation
    ) {
        if (response.nutritionPlan() == null || response.nutritionPlan().mealStructure() == null) {
            return response;
        }
        int mealCount = response.nutritionPlan().mealStructure().size();
        if (mealCount == 0) return response;
        var targets = preparation.calculatedTargets();
        List<AiRecommendationResponse.MealSuggestion> sourceMeals = response.nutritionPlan().mealStructure();
        List<AiRecommendationResponse.MealSuggestion> meals = java.util.stream.IntStream.range(0, mealCount)
                .mapToObj(index -> {
                    AiRecommendationResponse.MealSuggestion meal = sourceMeals.get(index);
                    return new AiRecommendationResponse.MealSuggestion(
                        meal.mealName(), meal.timeSuggest(), meal.foods(),
                        "Dinh dưỡng nạp vào: "
                                + share(targets.dailyCaloriesKcal(), mealCount, index, 2) + " kcal, "
                                + share(targets.proteinGrams(), mealCount, index, 2) + " g protein, "
                                + share(targets.carbGrams(), mealCount, index, 2) + " g carbs, "
                                + share(targets.fatGrams(), mealCount, index, 2) + " g fat."
                    );
                }).toList();
        return new AiRecommendationResponse(response.splitModel(), response.explanation(),
                response.workoutSchedule(), new AiRecommendationResponse.NutritionPlan(meals));
    }

    private java.math.BigDecimal share(java.math.BigDecimal total, int count, int index, int scale) {
        java.math.BigDecimal base = total.divide(java.math.BigDecimal.valueOf(count), scale, RoundingMode.HALF_UP);
        return (index == count - 1
                ? total.subtract(base.multiply(java.math.BigDecimal.valueOf(count - 1)))
                : base).setScale(scale, RoundingMode.HALF_UP);
    }

    private int recoveryDays(Byte workoutDaysPerWeek) {
        return workoutDaysPerWeek != null && workoutDaysPerWeek >= 5 ? 1 : 2;
    }

    private BusinessException generationFailed(String warningCode) {
        return new BusinessException(
                ErrorCode.RECOMMENDATION_GENERATION_FAILED,
                java.util.Map.of("recommendationPersisted", false, "retryable", true,
                        "warningCode", warningCode)
        );
    }

    private Long requireMemberId(AuthenticatedUserPrincipal principal) {
        if (principal == null || principal.getId() == null || principal.getId() <= 0) {
            throw new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR);
        }
        return principal.getId();
    }
}
