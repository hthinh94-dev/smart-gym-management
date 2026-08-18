package com.thinh.smartgym.recommendation.ai.port;

import com.thinh.smartgym.recommendation.ai.config.AiRecommendationProperties;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;

public interface AiRecommendationTransport {

    AiRecommendationResponse request(
            AiRecommendationRequest request,
            AiRecommendationProperties properties,
            String prompt
    );
}
