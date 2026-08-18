package com.thinh.smartgym.recommendation.service;

import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.member.entity.MemberProfile;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import com.thinh.smartgym.recommendation.calculator.CalculatedTargets;

import java.util.List;
import java.util.Objects;

public record RecommendationPreparation(
        Long memberId,
        MemberProfile profile,
        CalculatedTargets calculatedTargets,
        List<Exercise> exerciseWhitelist,
        AiRecommendationRequest aiRequest
) {

    public RecommendationPreparation {
        Objects.requireNonNull(memberId, "memberId must not be null");
        Objects.requireNonNull(profile, "profile must not be null");
        Objects.requireNonNull(calculatedTargets, "calculatedTargets must not be null");
        exerciseWhitelist = exerciseWhitelist == null ? List.of() : List.copyOf(exerciseWhitelist);
        Objects.requireNonNull(aiRequest, "aiRequest must not be null");
    }
}
