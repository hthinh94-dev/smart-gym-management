package com.thinh.smartgym.recommendation.ai.validation;

import com.thinh.smartgym.common.enums.DietaryPreference;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.member.entity.MemberProfile;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import com.thinh.smartgym.recommendation.calculator.CalculatedTargets;
import com.thinh.smartgym.recommendation.service.RecommendationPreparation;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AiRecommendationSchemaValidatorTest {

    @Test
    void validate_rejectsExerciseOutsideWhitelist() {
        RecommendationPreparation preparation = preparation(1L);
        AiRecommendationResponse response = response(2L, "Push Up");

        assertThatThrownBy(() -> new AiRecommendationSchemaValidator().validate(response, preparation))
                .isInstanceOf(AiRecommendationValidationException.class)
                .hasMessageContaining("whitelist");
    }

    @Test
    void validate_acceptsSafeResponseWithinWorkoutAndMealLimits() {
        RecommendationPreparation preparation = preparation(1L);
        AiRecommendationResponse response = response(1L, "Push Up");

        assertThatCode(() -> new AiRecommendationSchemaValidator().validate(response, preparation))
                .doesNotThrowAnyException();
    }

    private RecommendationPreparation preparation(Long exerciseId) {
        MemberProfile profile = mock(MemberProfile.class);
        when(profile.getWorkoutDaysPerWeek()).thenReturn((byte) 1);
        when(profile.getMealsPerDay()).thenReturn((byte) 1);
        when(profile.getFoodAllergies()).thenReturn(Set.of());
        when(profile.getExcludedFoods()).thenReturn(Set.of());
        when(profile.getDietaryPreference()).thenReturn(DietaryPreference.OMNIVORE);
        Exercise exercise = mock(Exercise.class);
        when(exercise.getId()).thenReturn(exerciseId);
        return new RecommendationPreparation(
                10L,
                profile,
                new CalculatedTargets(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE,
                        BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE),
                List.of(exercise),
                new com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest(
                        com.thinh.smartgym.common.enums.FitnessGoal.MAINTAIN,
                        Set.of(com.thinh.smartgym.common.enums.FitnessGoal.MAINTAIN),
                        com.thinh.smartgym.common.enums.FitnessLevel.BEGINNER,
                        1, 45, Set.of(), Set.of(), null, DietaryPreference.OMNIVORE, 1,
                        Set.of(), Set.of(),
                        new CalculatedTargets(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE,
                                BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE),
                        List.of()
                )
        );
    }

    private AiRecommendationResponse response(Long exerciseId, String name) {
        return new AiRecommendationResponse(
                "Full Body",
                "Safe plan",
                List.of(new AiRecommendationResponse.WorkoutDay(
                        1,
                        "Day 1",
                        List.of(new AiRecommendationResponse.WorkoutExercise(
                                exerciseId, name, 3, 10, BigDecimal.valueOf(7), 90, null
                        ))
                )),
                new AiRecommendationResponse.NutritionPlan(List.of(
                        new AiRecommendationResponse.MealSuggestion(
                                "Breakfast", "07:00", List.of("oatmeal"), "Safe meal"
                        )
                ))
        );
    }
}
