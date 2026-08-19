package com.thinh.smartgym.recommendation.ai.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thinh.smartgym.recommendation.ai.port.AiProviderException;
import org.junit.jupiter.api.Test;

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
    void parseResponse_rejectsMarkdownWrappedJson() {
        assertThatThrownBy(() -> transport.parseResponse("```json\n" + validJson() + "\n```"))
                .isInstanceOf(Exception.class);
    }

    private String validJson() {
        return """
                {
                  "splitModel":"Full Body",
                  "explanation":"Safe plan",
                  "workoutSchedule":[{
                    "dayNumber":1,
                    "dayName":"Day 1",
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
                    "foods":["Oatmeal"],
                    "description":"Balanced meal"
                  }]}
                }
                """;
    }
}
