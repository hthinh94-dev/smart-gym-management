package com.thinh.smartgym.recommendation.ai.adapter;

import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import com.thinh.smartgym.recommendation.ai.port.AiRecommendationClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@ConditionalOnProperty(
        prefix = "application.recommendation.ai",
        name = "enabled",
        havingValue = "false",
        matchIfMissing = true
)
public class DisabledAiRecommendationClient implements AiRecommendationClient {

    @Override
    public boolean isConfigured() {
        return false;
    }

    @Override
    public AiRecommendationResponse requestRecommendation(AiRecommendationRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        throw new IllegalStateException("AI recommendation provider is disabled.");
    }
}
