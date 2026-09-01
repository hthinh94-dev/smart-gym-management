package com.thinh.smartgym.recommendation.ai.prompt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thinh.smartgym.common.enums.ContraindicationTag;
import com.thinh.smartgym.common.enums.DietaryPreference;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.Equipment;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.FitnessLevel;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import com.thinh.smartgym.recommendation.calculator.CalculatedTargets;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RecommendationPromptBuilderTest {

    private final RecommendationPromptBuilder builder = new RecommendationPromptBuilder(new ObjectMapper());

    @Test
    void build_containsRequiredConstraintsAsEscapedJsonOnly() {
        String prompt = builder.build(request());

        assertThat(prompt)
                .contains("\"workoutDaysPerWeek\":3")
                .contains("\"maxSessionMinutes\":60")
                .contains("\"fitnessGoals\":[\"FAT_LOSS\",\"MUSCLE_GAIN\"]")
                .contains("\"availableEquipment\":[\"DUMBBELL\"]")
                .contains("\"injuryConstraints\":[\"LOWER_BACK_LOAD_LIMITED\"]")
                .contains("\"foodAllergies\":[\"Peanuts\"]")
                .contains("\"excludedFoods\":[\"Beef\"]")
                .contains("Return exactly one raw JSON object")
                .contains("exactly workoutDaysPerWeek workout days")
                .contains("exactly mealsPerDay meals")
                .contains("plannedRpe in 6..9")
                .contains("Exclude every foodAllergies and excludedFoods item")
                .contains("\"calculatedTargets\"")
                .contains("recoveryDaysBeforeNext")
                .contains("<quantity> g")
                .doesNotContain("```", "apiKey", "Authorization", "JWT_SECRET");
    }

    @Test
    void build_removesControlCharactersAndEmptyCollectionItems() {
        String prompt = builder.build(request());

        assertThat(prompt)
                .doesNotContain("\u0000", "\u0007", "\"\"")
                .contains("Limited shoulder rotation", "Peanuts", "Beef");
    }

    private AiRecommendationRequest request() {
        CalculatedTargets targets = new CalculatedTargets(
                BigDecimal.valueOf(22), BigDecimal.valueOf(1600), BigDecimal.valueOf(2400),
                BigDecimal.valueOf(2700), BigDecimal.valueOf(150), BigDecimal.valueOf(75),
                BigDecimal.valueOf(356.25)
        );
        return new AiRecommendationRequest(
                FitnessGoal.MUSCLE_GAIN,
                Set.of(FitnessGoal.MUSCLE_GAIN, FitnessGoal.FAT_LOSS),
                FitnessLevel.INTERMEDIATE,
                3,
                60,
                Set.of(Equipment.DUMBBELL),
                Set.of(ContraindicationTag.LOWER_BACK_LOAD_LIMITED),
                " Limited\u0000 shoulder\nrotation ",
                DietaryPreference.OMNIVORE,
                3,
                Set.of(" ", "Peanuts\u0007"),
                Set.of("Beef", ""),
                targets,
                List.of(new AiRecommendationRequest.AllowedExercise(
                        1L,
                        "Dumbbell Row",
                        MuscleGroup.BACK,
                        MovementPattern.PULL,
                        DifficultyLevel.INTERMEDIATE,
                        Set.of(Equipment.DUMBBELL)
                ))
        );
    }
}
