package com.thinh.smartgym.recommendation.ai.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.thinh.smartgym.common.enums.ContraindicationTag;
import com.thinh.smartgym.common.enums.DietaryPreference;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.Equipment;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.FitnessLevel;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.recommendation.ai.config.AiRecommendationProperties;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import com.thinh.smartgym.recommendation.ai.port.AiProviderException;
import com.thinh.smartgym.recommendation.calculator.CalculatedTargets;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HttpAiRecommendationTransportTest {

    private final HttpAiRecommendationTransport transport =
            new HttpAiRecommendationTransport(new ObjectMapper());

    @Test
    void parseResponse_acceptsPayloadMatchingResourceSchema() throws Exception {
        assertThat(transport.parseResponse(validJson())).satisfies(response -> {
            assertThat(response.splitModel()).isEqualTo("Full Body");
            assertThat(response.workoutSchedule()).hasSize(1);
            assertThat(response.nutritionPlan().mealStructure()).hasSize(1);
        });
    }

    @Test
    void parseResponse_rejectsAdditionalFieldBeforeDtoMapping() {
        String invalid = validJson().replace("\"splitModel\":\"Full Body\"",
                "\"splitModel\":\"Full Body\",\"calories\":2500");

        assertThatThrownBy(() -> transport.parseResponse(invalid))
                .isInstanceOf(AiProviderException.class)
                .extracting(exception -> ((AiProviderException) exception).getFailure())
                .isEqualTo(AiProviderException.Failure.INVALID_RESPONSE);
    }

    @Test
    void parseResponse_acceptsMarkdownWrappedJsonFromProvider() throws Exception {
        assertThat(transport.parseResponse("```json\n" + validJson() + "\n```").splitModel())
                .isEqualTo("Full Body");
    }

    @Test
    void parseResponse_readsGeminiCandidateText() throws Exception {
        String geminiResponse = """
                {"candidates":[{"content":{"parts":[{"text":%s}]}}]}
                """.formatted(new ObjectMapper().writeValueAsString(validJson()));

        assertThat(transport.parseResponse(geminiResponse).splitModel()).isEqualTo("Full Body");
    }

    @Test
    void geminiRequest_usesContentsAndStrictJsonResponseConfiguration() throws Exception {
        AiRecommendationProperties properties = new AiRecommendationProperties();
        properties.setProvider("gemini");
        properties.setModel("gemini-2.5-flash");
        properties.setBaseUrl("https://generativelanguage.googleapis.com/v1beta/models");
        properties.setApiKey("test-key");

        JsonNode body = transport.buildRequestBody(properties, request(), "safe prompt");
        assertThat(body.path("contents").path(0).path("role").asText()).isEqualTo("user");
        assertThat(body.path("contents").path(0).path("parts").path(0).path("text").asText())
                .isEqualTo("safe prompt");
        assertThat(body.path("generationConfig").path("responseMimeType").asText())
                .isEqualTo("application/json");
        JsonNode schema = body.path("generationConfig").path("responseJsonSchema");
        assertThat(body.path("generationConfig").has("responseSchema")).isFalse();
        assertThat(schema.path("additionalProperties").asBoolean()).isFalse();
        assertThat(schema.path("type").asText())
                .isEqualTo("object");
        assertThat(schema.path("properties").path("workoutSchedule").path("minItems").asInt())
                .isEqualTo(3);
        assertThat(schema.path("properties").path("workoutSchedule").path("maxItems").asInt())
                .isEqualTo(3);
        assertThat(schema.path("properties").path("nutritionPlan").path("properties")
                .path("mealStructure").path("minItems").asInt()).isEqualTo(3);
        assertThat(schema.path("properties").path("workoutSchedule").path("items")
                .path("properties").path("exercises").path("items").path("properties")
                .path("exerciseId").path("enum").get(0).asLong()).isEqualTo(42L);
        assertThat(schema.path("properties").path("workoutSchedule").path("items")
                .path("properties").path("exercises").path("items").path("properties")
                .path("plannedSets").path("maximum").asInt()).isEqualTo(5);
        assertThat(transport.buildRequestUri(properties).toString())
                .isEqualTo("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent");
    }

    private String validJson() {
        return """
                {
                  "splitModel":"Full Body",
                  "explanation":"Safe plan",
                  "workoutSchedule":[{
                    "dayNumber":1,
                    "dayName":"Day 1",
                    "recoveryDaysBeforeNext":2,
                    "exercises":[{
                      "exerciseId":1,
                      "exerciseName":"Push Up",
                      "plannedSets":3,
                      "plannedReps":10,
                      "plannedRpe":7,
                      "restSeconds":90,
                      "notes":null
                    }]
                  }],
                  "nutritionPlan":{"mealStructure":[{
                    "mealName":"Breakfast",
                    "timeSuggest":"07:00",
                    "foods":["Oatmeal - 80 g"],
                    "description":"Balanced meal"
                  }]}
                }
                """;
    }

    private AiRecommendationRequest request() {
        return new AiRecommendationRequest(
                FitnessGoal.MUSCLE_GAIN,
                Set.of(FitnessGoal.MUSCLE_GAIN),
                FitnessLevel.INTERMEDIATE,
                3,
                60,
                Set.of(Equipment.DUMBBELL),
                Set.of(ContraindicationTag.LOWER_BACK_LOAD_LIMITED),
                "Limited rotation",
                DietaryPreference.OMNIVORE,
                3,
                Set.of("Peanuts"),
                Set.of("Beef"),
                new CalculatedTargets(
                        BigDecimal.valueOf(22), BigDecimal.valueOf(1600), BigDecimal.valueOf(2400),
                        BigDecimal.valueOf(2700), BigDecimal.valueOf(150), BigDecimal.valueOf(75),
                        BigDecimal.valueOf(356.25)
                ),
                List.of(new AiRecommendationRequest.AllowedExercise(
                        42L, "Dumbbell Row", MuscleGroup.BACK, MovementPattern.PULL,
                        DifficultyLevel.INTERMEDIATE, Set.of(Equipment.DUMBBELL)
                ))
        );
    }
}
