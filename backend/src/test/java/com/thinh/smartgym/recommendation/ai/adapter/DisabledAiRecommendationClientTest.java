package com.thinh.smartgym.recommendation.ai.adapter;

import com.thinh.smartgym.common.enums.DietaryPreference;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.FitnessLevel;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import com.thinh.smartgym.recommendation.calculator.CalculatedTargets;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DisabledAiRecommendationClientTest {

    @Test
    void disabledProvider_isUnavailableAndCannotStartANetworkCall() {
        DisabledAiRecommendationClient client = new DisabledAiRecommendationClient();

        assertThat(client.isConfigured()).isFalse();
        assertThatThrownBy(() -> client.requestRecommendation(request()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("AI recommendation provider is disabled.")
                .hasMessageNotContaining("key")
                .hasMessageNotContaining("secret")
                .hasMessageNotContaining("Authorization");
    }

    private AiRecommendationRequest request() {
        BigDecimal one = BigDecimal.ONE;
        return new AiRecommendationRequest(
                FitnessGoal.MAINTAIN,
                Set.of(FitnessGoal.MAINTAIN),
                FitnessLevel.BEGINNER,
                3,
                45,
                Set.of(),
                Set.of(),
                null,
                DietaryPreference.OMNIVORE,
                3,
                Set.of(),
                Set.of(),
                new CalculatedTargets(one, one, one, one, one, one, one),
                List.of()
        );
    }
}
