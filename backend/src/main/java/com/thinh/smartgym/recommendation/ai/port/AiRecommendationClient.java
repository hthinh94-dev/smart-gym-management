package com.thinh.smartgym.recommendation.ai.port;

import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;

public interface AiRecommendationClient {

    boolean isConfigured();

    AiRecommendationResponse requestRecommendation(AiRecommendationRequest request);
}
