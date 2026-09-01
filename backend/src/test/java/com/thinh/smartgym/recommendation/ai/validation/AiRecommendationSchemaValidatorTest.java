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
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AiRecommendationSchemaValidatorTest {

    @Test
    void legacyPersistedDayDefaultsMissingRecoveryToOneDay() {
        AiRecommendationResponse.WorkoutDay day = new AiRecommendationResponse.WorkoutDay(
                1, "Day 1", 0, List.of(exercise(1L)));
        assertThat(day.recoveryDaysBeforeNext()).isEqualTo(1);
    }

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

    @Test
    void validate_rejectsDuplicateExerciseWithinSameDay() {
        RecommendationPreparation preparation = preparation(1L);
        AiRecommendationResponse safe = response(1L, "Push Up");
        AiRecommendationResponse.WorkoutExercise exercise = safe.workoutSchedule().getFirst().exercises().getFirst();
        AiRecommendationResponse response = new AiRecommendationResponse(
                safe.splitModel(), safe.explanation(),
                List.of(new AiRecommendationResponse.WorkoutDay(
                        1, "Day 1", List.of(exercise, exercise))),
                safe.nutritionPlan());

        assertThatThrownBy(() -> new AiRecommendationSchemaValidator().validate(response, preparation))
                .isInstanceOf(AiRecommendationValidationException.class)
                .hasMessageContaining("duplicated");
    }

    @Test
    void validate_rejectsPlannedValuesOutsideBusinessRange() {
        RecommendationPreparation preparation = preparation(1L);
        AiRecommendationResponse safe = response(1L, "Push Up");
        AiRecommendationResponse response = new AiRecommendationResponse(
                safe.splitModel(), safe.explanation(),
                List.of(new AiRecommendationResponse.WorkoutDay(
                        1, "Day 1", List.of(new AiRecommendationResponse.WorkoutExercise(
                        1L, "Push Up", 6, 10, BigDecimal.valueOf(7), 90, null)))),
                safe.nutritionPlan());

        assertThatThrownBy(() -> new AiRecommendationSchemaValidator().validate(response, preparation))
                .isInstanceOf(AiRecommendationValidationException.class)
                .hasMessageContaining("plannedSets");
    }

    @Test
    void validate_rejectsWorkoutDaysThatAreConsecutiveButOutOfOrder() {
        RecommendationPreparation preparation = preparation(1L, (byte) 2);
        AiRecommendationResponse.WorkoutExercise exercise = exercise(1L);
        AiRecommendationResponse response = new AiRecommendationResponse(
                "Full Body", "Safe plan",
                List.of(
                        new AiRecommendationResponse.WorkoutDay(2, "Day 2", List.of(exercise)),
                        new AiRecommendationResponse.WorkoutDay(1, "Day 1", List.of(exercise))
                ),
                meals());

        assertThatThrownBy(() -> new AiRecommendationSchemaValidator().validate(response, preparation))
                .isInstanceOf(AiRecommendationValidationException.class)
                .hasMessageContaining("ordered");
    }

    @Test
    void validate_rejectsMealWithMissingDescription() {
        RecommendationPreparation preparation = preparation(1L);
        AiRecommendationResponse safe = response(1L, "Push Up");
        AiRecommendationResponse response = new AiRecommendationResponse(
                safe.splitModel(), safe.explanation(), safe.workoutSchedule(),
                new AiRecommendationResponse.NutritionPlan(List.of(
                        new AiRecommendationResponse.MealSuggestion(
                                "Breakfast", "07:00", List.of("Oatmeal - 80 g"), " ")
                )));

        assertThatThrownBy(() -> new AiRecommendationSchemaValidator().validate(response, preparation))
                .isInstanceOf(AiRecommendationValidationException.class)
                .hasMessageContaining("description");
    }

    @Test
    void validate_rejectsMealWithoutMeasuredQuantity() {
        RecommendationPreparation preparation = preparation(1L);
        AiRecommendationResponse safe = response(1L, "Push Up");
        AiRecommendationResponse response = new AiRecommendationResponse(
                safe.splitModel(), safe.explanation(), safe.workoutSchedule(),
                new AiRecommendationResponse.NutritionPlan(List.of(
                        new AiRecommendationResponse.MealSuggestion(
                                "Breakfast", "07:00", List.of("Oatmeal"), "Safe meal")
                )));

        assertThatThrownBy(() -> new AiRecommendationSchemaValidator().validate(response, preparation))
                .isInstanceOf(AiRecommendationValidationException.class)
                .hasMessageContaining("unsafe");
    }

    @Test
    void validate_rejectsRecoveryOutsideOneToThreeDays() {
        RecommendationPreparation preparation = preparation(1L);
        AiRecommendationResponse safe = response(1L, "Push Up");
        AiRecommendationResponse response = new AiRecommendationResponse(
                safe.splitModel(), safe.explanation(),
                List.of(new AiRecommendationResponse.WorkoutDay(
                        1, "Day 1", 4, safe.workoutSchedule().getFirst().exercises())),
                safe.nutritionPlan());

        assertThatThrownBy(() -> new AiRecommendationSchemaValidator().validate(response, preparation))
                .isInstanceOf(AiRecommendationValidationException.class)
                .hasMessageContaining("recoveryDaysBeforeNext");
    }

    private RecommendationPreparation preparation(Long exerciseId) {
        return preparation(exerciseId, (byte) 1);
    }

    private RecommendationPreparation preparation(Long exerciseId, byte workoutDays) {
        MemberProfile profile = mock(MemberProfile.class);
        when(profile.getWorkoutDaysPerWeek()).thenReturn(workoutDays);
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
                        workoutDays, 45, Set.of(), Set.of(), null, DietaryPreference.OMNIVORE, 1,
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
                meals()
        );
    }

    private AiRecommendationResponse.WorkoutExercise exercise(Long exerciseId) {
        return new AiRecommendationResponse.WorkoutExercise(
                exerciseId, "Push Up", 3, 10, BigDecimal.valueOf(7), 90, null);
    }

    private AiRecommendationResponse.NutritionPlan meals() {
        return new AiRecommendationResponse.NutritionPlan(List.of(
                new AiRecommendationResponse.MealSuggestion(
                        "Breakfast", "07:00", List.of("Oatmeal - 80 g"), "Safe meal"
                )
        ));
    }
}
